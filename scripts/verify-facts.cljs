#!/usr/bin/env nbb
;; Re-checks every source in facts.edn against the live authority.
;;
;;   nbb scripts/verify-facts.cljs                (from the repository root)
;;   nbb scripts/verify-facts.cljs --facts <path>
;;
;; Three exit codes, on purpose:
;;   0  every source checked out
;;   1  a source did not check out          -- the register is wrong
;;   2  the run could not answer            -- NOT a pass
;;
;; 2 exists because a check that could not run must not return the same value
;; as a check that ran and found nothing. An unreadable facts.edn, a source
;; that could not be reached, an empty register, or a self-test that did not
;; discriminate are all 2, and all of them print REFUSED.
;;
;; ── THE THREE CHECKS ARE NOT INTERCHANGEABLE
;;
;;   :e-gov-law-id   Resolve the id through the e-Gov law API and require the
;;                   title, the law number, the REPEAL status and the REVISION
;;                   status to match the register. HTTP status is never
;;                   consulted here; see the host note below.
;;
;;   :page-identity  2xx, AND the final URL is still the page asked for, AND
;;                   the declared charset, AND the <title> matches.
;;
;;   :page-text      All of :page-identity, plus every string in
;;                   :page/must-contain present in the de-tagged body -- after
;;                   each needle has been cleared against the host's own 404
;;                   page.
;;
;; ── A REPEALED ACT ANSWERS EXACTLY LIKE A LIVE ONE
;;
;; This is the check this verifier exists for. 行政機関個人情報保護法 was
;; repealed on 2022-04-01 by 令和三年法律第三十七号 and folded into APPI. Ask
;; the API about it today and it answers total_count 1, with the title and the
;; law number matching what a citer would have written down. A verifier that
;; compares only title and number reports PASS for a statute that has not
;; existed for years -- and in this policy area those repealed Acts governed
;; precisely the public-sector data handling this repository advises on.
;;
;; The distinguishing field is repeal_status / repeal_date, declared per entry
;; and re-measured here.
;;
;; It is NOT remain_in_force. That field reads like the answer and is not:
;; live APPI carries remain_in_force false, the same value the repealed Act
;; carries. Keying on it would mark every live statute in the register dead.
;;
;; ── A NEEDLE THAT IS ON THE 404 PAGE IS NOT A NEEDLE
;;
;; www.ppc.go.jp answers a real 404, but its 404 body is a full ~35 KB page
;; with the entire site chrome attached. Measured present ON THAT 404 PAGE:
;;
;;   個人情報保護委員会  〒105-0001  東京都港区虎ノ門二丁目２－３
;;   虎ノ門アルセアタワー12階  03-6457-9680  令和７年11月25日
;;   漏えい等  オプトアウト  認定個人情報保護団体
;;
;; So "fetch the access page and look for the postcode" passes on a page that
;; does not exist. This verifier does not leave that to the care of whoever
;; writes the next entry: it fetches each host's 404 body once and FAILS any
;; :page/must-contain string found on it, with reason :chrome-needle. A needle
;; that cannot discriminate is a finding, not a detail.
;;
;; ── laws.e-gov.go.jp CANNOT BE CHECKED AS A PAGE AT ALL
;;
;; Measured: /law/415AC0000000057 (real) and /law/999ZZ9999999999 (invented)
;; both answer HTTP 200, at the requested URL with no redirect, with 696-byte
;; bodies and the identical title "e-Gov 法令検索". Status, final URL and title
;; all agree between a real citation and an invented one.
;;
;; That is worse than a soft 404, where at least the landing URL gives the lie
;; away. Here there is nothing left for a page check to compare, so the host is
;; declared :indistinguishable, page-check entries on it are REFUSED, and the
;; indistinguishability is re-measured every run by fetching both a known-real
;; path and a path that does not exist and requiring them to still agree. If
;; the host ever starts telling them apart, the API-only rule for law
;; citations could be revisited and this is what would notice.
;;
;; ── NINE SELF-TESTS, EACH ASSERTING THE REASON AND NOT THE VERDICT
;; A negative test that only asserts "it went red" counts a run that went red
;; for an unrelated cause as a discriminating one. Each self-test drives the
;; real check function and requires a specific :reason keyword back:
;;
;;   :nonexistent-law      an invented law id must not resolve
;;   :repeal-status-drift  a REAL repealed Act (415AC0000000058) declared as
;;                         in force -- the negative control is a statute from
;;                         this policy area, not a fabricated id
;;   :title-drift          a real page with the wrong expected title
;;   :not-2xx              a path this host refuses
;;   :unexpected-redirect  the un-slashed access URL with no declared redirect
;;   :missing-text         a real page missing a sentinel string
;;   :chrome-needle        a needle measured present on the host's 404 page
;;   :blind-host           a page check aimed at laws.e-gov.go.jp
;;   :charset-drift        a real UTF-8 page declared as Shift_JIS
;;
;; If any of them does not come back with its own reason, the run exits 2 and
;; reports nothing about the register.
;;
;; What the charset self-test does and does not establish: every source in this
;; register measured UTF-8, so it drives the COMPARISON (a real page declared
;; wrong) and not the decoder. If a non-UTF-8 source is ever added -- older
;; 官庁 pages are commonly Windows-31J -- the decoder becomes load-bearing and
;; this self-test should be re-pointed at it.
;;
;; ── THE REASON IS PRINTED, NOT JUST THE VERDICT
;; Every non-pass line carries its :reason in brackets -- FAIL[chrome-needle],
;; not bare FAIL. The self-tests assert the reason rather than the colour
;; because a run that goes red for an unrelated cause is not a discriminating
;; one; an outside harness checking this verifier deserves the same handle.
;;
;; ── THE LAW LOOKUPS ARE CONCURRENT AND THE API THROTTLES. Running this in a
;; tight loop makes laws.e-gov.go.jp answer HTML instead of JSON. That is
;; reported as REFUSED, not as a pass and not as a register error, because a
;; throttled run establishes nothing either way.
;;
;; ── WHY fetch AND NOT curl. Some go.jp hosts answer 403 to curl over both
;; HTTP/2 and HTTP/1.1, with or without a browser User-Agent, while answering
;; 200 with full content to fetch at the same moment -- the block is on the TLS
;; fingerprint. A curl-based verifier records a reachable authority as
;; permanently unreachable and looks like it measured that. It measured its own
;; client.

(ns verify-facts
  (:require [clojure.edn :as edn]
            [clojure.string :as str]
            [promesa.core :as p]
            ["fs" :as fs]
            ["process" :as process]))

(def argv (vec (drop 2 (js->clj (.-argv process)))))

(defn- arg [flag default]
  (let [i (.indexOf (into-array argv) flag)]
    (if (and (>= i 0) (< (inc i) (count argv))) (nth argv (inc i)) default)))

(def facts-path (arg "--facts" "facts.edn"))

(def UA (str "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36"
             " (KHTML, like Gecko) Chrome/126 Safari/537.36"))
(def TIMEOUT-MS 25000)

;; Used only by the self-tests. None is a citation and none is in facts.edn,
;; except REPEALED-LAW-ID, which deliberately is -- as a repealed entity, so
;; the negative control is a real statute rather than an invented id.
(def NONEXISTENT-LAW-ID "999ZZ9999999999")
(def REPEALED-LAW-ID "415AC0000000058")
(def NONEXISTENT-PATH "/no-such-page-zzz999.html")
(def SENTINEL-TEXT "この文字列は実在の官庁ページには存在しない")
(def BLIND-HOST "laws.e-gov.go.jp")

(defn- die! [code msg]
  (println msg)
  (.exit process code))

(defn- refuse! [msg]
  (die! 2 (str "REFUSED\t" msg "\n"
               "Refusing to report a pass on a run that could not answer.")))

(defn- with-timeout [f]
  (let [ctrl (js/AbortController.)
        timer (js/setTimeout #(.abort ctrl) TIMEOUT-MS)]
    (-> (f (.-signal ctrl))
        (.then (fn [r] (js/clearTimeout timer) r))
        (.catch (fn [e] (js/clearTimeout timer) {:error (str (.-message e))})))))

(defn- normalise [s]
  (some-> s (str/replace #"\s+" " ") str/trim))

(defn- page-title [body]
  (normalise (second (re-find #"(?is)<title[^>]*>(.*?)</title>" body))))

(defn- de-tag [body]
  (-> body
      (str/replace #"(?s)<script.*?</script>" " ")
      (str/replace #"(?s)<style.*?</style>" " ")
      (str/replace #"(?s)<[^>]+>" " ")
      (str/replace #"\s+" " ")))

(defn- canon-charset
  "Fold the aliases these hosts actually send onto the label TextDecoder wants."
  [c]
  (let [c (str/lower-case (or c ""))]
    (cond
      (contains? #{"windows-31j" "shift_jis" "shift-jis" "sjis" "x-sjis" "cp932" "ms932"} c) "shift_jis"
      (contains? #{"euc-jp" "eucjp" "x-euc-jp"} c) "euc-jp"
      (str/blank? c) "utf-8"
      :else c)))

(defn- pick-charset
  "Content-Type wins, then a meta tag. The meta tag is read from a provisional
  UTF-8 decode, which is safe because the declaration itself is ASCII."
  [content-type utf8-probe]
  (canon-charset
    (or (second (re-find #"(?i)charset=[\"']?([\w\-]+)" (or content-type "")))
        (second (re-find #"(?i)charset=[\"']?([\w\-]+)" (or utf8-probe "")))
        "utf-8")))

(defn- fetch-page
  "{:status :final :charset :title :text} or {:error ..}. Follows redirects on
  purpose -- the point is to see WHERE it lands, which a no-follow fetch cannot
  say. Reads bytes rather than text() so the charset is ours to decide."
  [url]
  (with-timeout
    (fn [sig]
      (.then (js/fetch url #js {:redirect "follow" :signal sig
                                :headers #js {"User-Agent" UA
                                              "Accept" "text/html,application/xhtml+xml,*/*;q=0.8"}})
             (fn [res]
               (.then (.arrayBuffer res)
                      (fn [buf]
                        (let [u8 (js/Uint8Array. buf)
                              probe (.decode (js/TextDecoder. "utf-8") u8)
                              cs (pick-charset (.get (.-headers res) "content-type") probe)
                              body (try (.decode (js/TextDecoder. cs) u8)
                                        (catch :default _ probe))]
                          {:status (.-status res)
                           :final (.-url res)
                           :charset cs
                           :title (page-title body)
                           :bytes (.-length u8)
                           :text (de-tag body)}))))))))

(defn- fetch-json
  "The content type is checked before parsing, so a host that answers HTML --
  a throttle page, an outage notice, an edge error -- is reported as that,
  rather than as an opaque \"Unexpected token '<'\"."
  [url]
  (with-timeout
    (fn [sig]
      (.then (js/fetch url #js {:signal sig
                                :headers #js {"User-Agent" UA "Accept" "application/json"}})
             (fn [res]
               (let [ct (or (.get (.-headers res) "content-type") "")]
                 (cond
                   (not (.-ok res)) {:error (str "HTTP " (.-status res))}
                   (not (str/includes? (str/lower-case ct) "json"))
                   {:error (str "HTTP " (.-status res) " but content-type " (pr-str ct)
                                " -- the host answered a page, not the API")}
                   :else (.then (.json res)
                                (fn [j] {:json (js->clj j :keywordize-keys true)})))))))))

;; --- law checks ---------------------------------------------------------

(defn- egov-lookup
  "Ask the law API about one id. The repeal and revision fields are carried
  back deliberately: without them a repealed Act is indistinguishable from a
  live one, because the title and the law number of a repealed Act are still
  its title and its law number."
  [id]
  (p/let [r (fetch-json (str "https://laws.e-gov.go.jp/api/2/laws?law_id=" id))]
    (if (:error r)
      {:error (:error r)}
      (let [total (:total_count (:json r))
            hit (first (:laws (:json r)))]
        (if (or (nil? total) (zero? total) (nil? hit))
          {:missing true :total total}
          {:title (get-in hit [:revision_info :law_title])
           :num (get-in hit [:law_info :law_num])
           :repeal (get-in hit [:revision_info :repeal_status])
           :repeal-date (get-in hit [:revision_info :repeal_date])
           :revision (get-in hit [:revision_info :current_revision_status])})))))

(defn- check-egov [e]
  (let [id (:egov/law-id e)
        want-repeal (:egov/repeal-status e)
        want-revision (:egov/revision-status e)]
    (cond
      (str/blank? (str id))
      (p/resolved {:verdict :refused :reason :no-law-id
                   :why "tagged :e-gov-law-id but has no :egov/law-id"})

      (str/blank? (str want-repeal))
      (p/resolved {:verdict :refused :reason :no-repeal-declaration
                   :why (str "no :egov/repeal-status. A repealed Act answers "
                             "with a matching title and law number, so an "
                             "entry that does not declare its repeal state "
                             "cannot be established by this check.")})

      (str/blank? (str want-revision))
      (p/resolved {:verdict :refused :reason :no-revision-declaration
                   :why "no :egov/revision-status"})

      :else
      (p/let [r (egov-lookup id)]
        (cond
          (:error r) {:verdict :refused :reason :law-api-unreachable
                      :why (str "law API unreachable: " (:error r))}

          (:missing r) {:verdict :fail :reason :nonexistent-law
                        :why (str "law id " id " does not exist (total_count "
                                  (pr-str (:total r))
                                  ") -- the /law/ URL still answers 200")}

          (not= (:title r) (:egov/law-title e))
          {:verdict :fail :reason :law-title-drift
           :why (str "title drift: register " (pr-str (:egov/law-title e))
                     " vs API " (pr-str (:title r)))}

          (not= (:num r) (:egov/law-num e))
          {:verdict :fail :reason :law-num-drift
           :why (str "law number drift: register " (pr-str (:egov/law-num e))
                     " vs API " (pr-str (:num r)))}

          (not= (:repeal r) want-repeal)
          {:verdict :fail :reason :repeal-status-drift
           :why (str "repeal status drift: register " (pr-str want-repeal)
                     " vs API " (pr-str (:repeal r))
                     " (repeal_date " (pr-str (:repeal-date r)) ")"
                     " -- the title and the law number matched, so nothing "
                     "else here would have caught this")}

          (and (= "Repeal" (:repeal r))
               (not= (:repeal-date r) (:egov/repeal-date e)))
          {:verdict :fail :reason :repeal-date-drift
           :why (str "repeal date drift: register " (pr-str (:egov/repeal-date e))
                     " vs API " (pr-str (:repeal-date r)))}

          (not= (:revision r) want-revision)
          {:verdict :fail :reason :revision-status-drift
           :why (str "revision status drift: register " (pr-str want-revision)
                     " vs API " (pr-str (:revision r))
                     " -- the statute is still in force but the revision the "
                     "API answers with has moved; re-read the amendment before "
                     "re-pinning this")}

          :else {:verdict :pass
                 :detail (str (:title r) " / " (:num r)
                              " / repeal=" (:repeal r)
                              " / " (:revision r))})))))

;; --- page checks --------------------------------------------------------

(defn- check-page
  "Shared by :page-identity and :page-text. `text?` decides whether
  :page/must-contain is consulted -- and a register entry that carries
  must-contain without asking for it is itself a finding, because a declared
  check that nothing runs is the failure this file is built against.

  `chrome` is the host's own 404 body, or nil when it could not be had. Any
  needle present in it is rejected before the page is even fetched: it would
  have passed on a page that does not exist."
  [e text? chrome blind-hosts]
  (let [url (:source/url e)
        host (try (.-host (js/URL. url)) (catch :default _ nil))
        expect-final (or (:page/redirects-to e) url)
        expect-cs (canon-charset (or (:page/charset e) "utf-8"))
        needles (vec (:page/must-contain e))
        chrome-hits (when chrome (filterv #(str/includes? chrome %) needles))]
    (cond
      (contains? (set blind-hosts) host)
      (p/resolved {:verdict :refused :reason :blind-host
                   :why (str host " is declared :indistinguishable -- a path "
                             "that does not exist answers 2xx at the requested "
                             "URL with the same title as a real one, so a page "
                             "check on this host establishes nothing. Resolve "
                             "this through the API instead.")})

      (and text? (empty? needles))
      (p/resolved {:verdict :refused :reason :no-needles
                   :why "tagged :page-text but has no :page/must-contain"})

      (and (not text?) (seq needles))
      (p/resolved {:verdict :fail :reason :unchecked-needles
                   :why (str "carries :page/must-contain " (pr-str needles)
                             " but is tagged :page-identity, so nothing reads it")})

      (seq chrome-hits)
      (p/resolved {:verdict :fail :reason :chrome-needle
                   :why (str "needle(s) " (pr-str chrome-hits)
                             " are present on " host "'s own 404 page, so they "
                             "would pass for a page that does not exist. Pick a "
                             "string from the page body, not the site chrome.")})

      :else
      (p/let [r (fetch-page url)]
        (cond
          (:error r) {:verdict :refused :reason :unreachable
                      :why (str "unreachable: " (:error r))}

          (not (<= 200 (:status r) 299))
          {:verdict :fail :reason :not-2xx :why (str "HTTP " (:status r))}

          (not= (:final r) expect-final)
          {:verdict :fail :reason (if (:page/redirects-to e)
                                    :redirect-target-drift
                                    :unexpected-redirect)
           :why (str "landed on " (pr-str (:final r)) ", expected "
                     (pr-str expect-final)
                     " -- a 2xx from somewhere else is not this page")}

          (not= (:charset r) expect-cs)
          {:verdict :fail :reason :charset-drift
           :why (str "charset drift: register declares " (pr-str expect-cs)
                     ", host served " (pr-str (:charset r))
                     " -- every string compared below would be decoded wrong")}

          (not= (:title r) (:page/title e))
          {:verdict :fail :reason :title-drift
           :why (str "title drift: register " (pr-str (:page/title e))
                     " vs live " (pr-str (:title r)))}

          :else
          (let [missing (filterv #(not (str/includes? (:text r) %)) needles)]
            (if (seq missing)
              {:verdict :fail :reason :missing-text
               :why (str "absent from the page: " (pr-str missing))}
              {:verdict :pass
               :detail (str "HTTP " (:status r) " / " (:charset r) " / " (:title r)
                            (when (seq needles)
                              (str " / " (count needles) " body string(s) present")))})))))))

(defn- check [e chrome-by-host blind-hosts]
  (let [host (when (:source/url e)
               (try (.-host (js/URL. (:source/url e))) (catch :default _ nil)))
        chrome (get chrome-by-host host)]
    (case (:source/verify e)
      :e-gov-law-id (check-egov e)
      :page-identity (check-page e false chrome blind-hosts)
      :page-text (check-page e true chrome blind-hosts)
      (p/resolved {:verdict :refused :reason :unknown-verify
                   :why (str "unknown :source/verify " (pr-str (:source/verify e)))}))))

;; --- the hosts the page checks rest on ----------------------------------

(defn- check-host
  "Fetch a path that does not exist and compare with what the register says the
  host does. For an :indistinguishable host, also fetch a path that DOES exist
  and require the two to still be indistinguishable -- otherwise the register
  would keep refusing page checks on a host that had started answering them."
  [h]
  (let [host (:host/name h)
        url (str "https://" host NONEXISTENT-PATH)]
    (p/let [r (fetch-page url)]
      (cond
        (:error r)
        {:verdict :refused :reason :host-unreachable
         :why (str host " could not be reached: " (:error r))
         :chrome nil}

        (= :not-found (:host/missing-path h))
        (if (<= 200 (:status r) 299)
          {:verdict :fail :reason :host-soft-404
           :why (str host " now answers HTTP " (:status r) " for " NONEXISTENT-PATH
                     " (landed on " (pr-str (:final r)) ", title " (pr-str (:title r))
                     "). The register says it refuses unknown paths; every "
                     ":page-identity entry on this host rested on that.")
           :chrome nil}
          {:verdict :pass
           :detail (str "HTTP " (:status r) " for a path that does not exist"
                        " (" (:bytes r) " bytes of chrome, screened against "
                        "every needle)")
           :chrome (:text r)})

        (= :indistinguishable (:host/missing-path h))
        (p/let [real (fetch-page (str "https://" host (:host/known-real-path h)))]
          (cond
            (:error real)
            {:verdict :refused :reason :host-unreachable
             :why (str host (:host/known-real-path h) " could not be reached: "
                       (:error real))
             :chrome nil}

            (not (and (= (:status r) (:status real))
                      (= (:title r) (:title real))
                      (= (:final r) url)))
            {:verdict :fail :reason :host-now-discriminates
             :why (str host " now tells a real path from an invented one: "
                       "real=" (:status real) "/" (pr-str (:title real))
                       " vs missing=" (:status r) "/" (pr-str (:title r))
                       " landing on " (pr-str (:final r))
                       ". The register refuses page checks on this host because "
                       "it could not. That reason has expired -- revisit it.")
             :chrome nil}

            :else
            {:verdict :pass
             :detail (str "a real path and an invented one are still "
                          "indistinguishable: both HTTP " (:status r) ", both "
                          (pr-str (:title r)) ", no redirect")
             :chrome nil}))

        :else
        {:verdict :refused :reason :unknown-host-behaviour
         :why (str "unknown :host/missing-path " (pr-str (:host/missing-path h)))
         :chrome nil}))))

;; --- the register's own claims about itself -----------------------------

(defn- coverage-findings [entities sourced hosts]
  (let [cov (first (filter #(= :coverage (:source/kind %)) entities))
        page-hosts (into #{} (keep (fn [e]
                                     (when (#{:page-identity :page-text} (:source/verify e))
                                       (.-host (js/URL. (:source/url e)))))
                                   sourced))
        declared-hosts (into #{} (map :host/name hosts))]
    (if-not cov
      ["facts.edn has no :coverage entity -- it never says what it leaves out"]
      (let [by (frequencies (map :source/verify sourced))
            ids (map :source/id sourced)
            urls (map :source/url sourced)
            undeclared (sort (remove declared-hosts page-hosts))
            repealed (filter #(= :repealed-statute (:source/kind %)) sourced)
            mislabelled (filter #(and (= :statute (:source/kind %))
                                      (false? (:law/in-force %)))
                                sourced)
            unsourced-repeal (filter #(and (= :repealed-statute (:source/kind %))
                                           (not= "Repeal" (:egov/repeal-status %)))
                                     sourced)]
        (cond-> []
          (not= (:coverage/entries cov) (count sourced))
          (conj (str ":coverage/entries says " (:coverage/entries cov)
                     ", file has " (count sourced)))
          (not= (:coverage/by-verify cov) by)
          (conj (str ":coverage/by-verify says " (pr-str (:coverage/by-verify cov))
                     ", file has " (pr-str by)))
          (not= (count ids) (count (set ids)))
          (conj "duplicate :source/id -- the join key is not a key")
          (not= (count urls) (count (set urls)))
          (conj "duplicate :source/url -- the same source counted twice")
          (seq undeclared)
          (conj (str "page entries on hosts with no :host-behaviour entity: "
                     (pr-str undeclared)
                     " -- their checks rest on an assumption nothing measures"))
          (empty? repealed)
          (conj (str "no :repealed-statute entity. The repeal check's negative "
                     "control is a real repealed Act from this register; "
                     "without one the self-test has nothing to drive and the "
                     "check would pass by not running."))
          (seq mislabelled)
          (conj (str "entities tagged :statute but carrying :law/in-force false: "
                     (pr-str (map :source/id mislabelled))
                     " -- a repealed instrument must be :repealed-statute so it "
                     "cannot be read as citable"))
          (seq unsourced-repeal)
          (conj (str ":repealed-statute entities not declaring "
                     ":egov/repeal-status \"Repeal\": "
                     (pr-str (map :source/id unsourced-repeal)))))))))

;; --- self-tests ---------------------------------------------------------
;; Each drives the real check function and requires its own :reason back.

(defn- expect-reason [label want r]
  (if (= want (:reason r))
    {:ok true :detail (str label " -> " (name want))}
    {:ok false
     :why (str label " came back " (pr-str (:verdict r)) " / " (pr-str (:reason r))
               ", wanted " (pr-str want) ". " (:why r))}))

(defn- self-test-nonexistent-law []
  (p/let [r (egov-lookup NONEXISTENT-LAW-ID)]
    (cond
      (:error r) {:ok false :fatal true
                  :why (str "law API unreachable (" (:error r) ")")}
      (:missing r) {:ok true
                    :detail (str NONEXISTENT-LAW-ID " does not resolve (total_count "
                                 (pr-str (:total r)) ") though its /law/ URL answers 200")}
      :else {:ok false
             :why (str NONEXISTENT-LAW-ID " resolved to " (pr-str (:title r))
                       " -- the e-Gov branch cannot tell an invented id from a real one")})))

(defn- self-test-repealed-law [repealed]
  ;; The sharp one. Take a genuinely repealed Act out of the register, declare
  ;; it as in force, and require the run to catch it -- with the title and the
  ;; law number left correct, so nothing but the repeal field can.
  (if-not repealed
    (p/resolved {:ok false :fatal true
                 :why (str "no :repealed-statute entity in the register, so the "
                           "repeal branch has nothing real to drive and this "
                           "self-test would pass by not running")})
    (p/let [r (check-egov (assoc repealed :egov/repeal-status "None"
                                          :egov/revision-status "CurrentEnforced"))]
      (expect-reason (str "genuinely repealed Act (" (:egov/law-id repealed)
                          ", repealed " (:egov/repeal-date repealed)
                          ") declared in force, title and law number left correct")
                     :repeal-status-drift r))))

(defn- self-test-title [probe chrome]
  (p/let [r (check-page (assoc probe :page/title "この題名ではない") false chrome #{})]
    (expect-reason "wrong expected title" :title-drift r)))

(defn- self-test-not-found [probe chrome]
  (let [host (.-host (js/URL. (:source/url probe)))]
    (p/let [r (check-page {:source/url (str "https://" host NONEXISTENT-PATH)
                           :page/title "お探しのページが見つかりません ｜個人情報保護委員会"}
                          false chrome #{})]
      (expect-reason (str "a path " host " does not serve") :not-2xx r))))

(defn- self-test-redirect [redirecting chrome]
  ;; The register declares this hop; strip the declaration and the same URL
  ;; must stop being establishable.
  (if-not redirecting
    (p/resolved {:ok false :fatal true
                 :why (str "no entry declares :page/redirects-to, so the "
                           "redirect branch is never exercised and this "
                           "self-test would pass by not running")})
    (p/let [r (check-page (dissoc redirecting :page/redirects-to) false chrome #{})]
      (expect-reason (str "declared redirect (" (:source/id redirecting)
                          ") with the declaration removed")
                     :unexpected-redirect r))))

(defn- self-test-text [probe chrome]
  (p/let [r (check-page (assoc probe :source/verify :page-text
                                     :page/must-contain [SENTINEL-TEXT])
                        true chrome #{})]
    (expect-reason "sentinel string that is not on the page" :missing-text r)))

(defn- self-test-chrome-needle [probe chrome]
  ;; The needle screen. "個人情報保護委員会" IS on the page asked for -- and it
  ;; is also on the host's 404, so it establishes nothing. Without the screen
  ;; this returns a pass, which is exactly the failure being guarded.
  (if-not chrome
    (p/resolved {:ok false :fatal true
                 :why (str "no 404 body was captured for this host, so the "
                           "needle screen never runs and every needle would be "
                           "accepted unchecked")})
    (p/let [r (check-page (assoc probe :source/verify :page-text
                                       :page/must-contain ["個人情報保護委員会"])
                          true chrome #{})]
      (expect-reason "a needle that is on the host's own 404 page" :chrome-needle r))))

(defn- self-test-blind-host [chrome]
  (p/let [r (check-page {:source/url (str "https://" BLIND-HOST "/law/415AC0000000057")
                         :page/title "e-Gov 法令検索"}
                        false chrome #{BLIND-HOST})]
    (expect-reason (str "a page check aimed at " BLIND-HOST
                        ", where a real and an invented path agree on status, "
                        "URL and title")
                   :blind-host r)))

(defn- self-test-charset [probe chrome]
  ;; Every source here measured UTF-8, so this drives the COMPARISON, not the
  ;; decoder: a real UTF-8 page declared as Shift_JIS must not establish.
  (p/let [r (check-page (assoc probe :page/charset "Shift_JIS") false chrome #{})]
    (expect-reason (str "a real UTF-8 page (" (:source/id probe)
                        ") declared as Shift_JIS")
                   :charset-drift r)))

;; --- run ----------------------------------------------------------------

(defn- read-facts
  "Read facts.edn as EXACTLY ONE top-level form.

  edn/read-string returns the first form and discards the rest of the string,
  so a register with a broken or extra entity appended after the closing
  bracket parses cleanly and verifies green -- the appended text is never seen
  by anything. Wrapping the file in one more vector turns \"there is trailing
  content\" into either a reader error or a count, both of which are answerable."
  []
  (let [text (try (fs/readFileSync facts-path "utf8")
                  (catch :default e
                    (refuse! (str "cannot read " facts-path ": " (.-message e)))))
        forms (try (edn/read-string (str "[" text "\n]"))
                   (catch :default e
                     (refuse! (str "cannot read " facts-path ": " (.-message e)))))]
    (if (= 1 (count forms))
      (first forms)
      (refuse! (str facts-path " holds " (count forms) " top-level forms. "
                    "Only the first would ever be read, so the rest would be "
                    "silently ignored.")))))

(let [data (read-facts)]
  (when-not (vector? data)
    (refuse! (str facts-path " is not tx-data (expected a vector of maps)")))
  (let [entities (filterv map? data)
        sourced (filterv :source/url entities)
        hosts (filterv #(= :host-behaviour (:source/kind %)) entities)
        blind-hosts (into #{} (comp (filter #(= :indistinguishable (:host/missing-path %)))
                                    (map :host/name))
                          hosts)
        probe (first (filter #(and (= :page-identity (:source/verify %))
                                   (nil? (:page/redirects-to %))
                                   (not (contains? blind-hosts
                                                   (.-host (js/URL. (:source/url %))))))
                             sourced))
        redirecting (first (filter :page/redirects-to sourced))
        repealed (first (filter #(= :repealed-statute (:source/kind %)) sourced))]
    (cond
      (zero? (count sourced))
      (refuse! (str facts-path " declares 0 sources. An empty register is not a "
                    "clean register."))

      (zero? (count hosts))
      (refuse! (str facts-path " declares no :host-behaviour. The page checks "
                    "would rest on an assumption nothing measures."))

      (nil? probe)
      (refuse! (str facts-path " has no plain :page-identity entry to drive the "
                    "page self-tests with. They would pass by not running."))

      :else
      ;; Host behaviours run FIRST: the 404 bodies they collect are the screen
      ;; every needle is measured against, and several self-tests need them.
      (p/let [host-results (p/all (mapv (fn [h] (p/let [r (check-host h)]
                                                  (assoc r :entity h)))
                                        hosts))]
        (let [host-results (vec host-results)
              chrome-by-host (into {} (keep (fn [r]
                                              (when (:chrome r)
                                                [(:host/name (:entity r)) (:chrome r)]))
                                            host-results))
              probe-chrome (get chrome-by-host (.-host (js/URL. (:source/url probe))))
              bad-hosts (filterv #(not= :pass (:verdict %)) host-results)]
          (doseq [r host-results]
            (println (str "HOST\t" (str/upper-case (name (:verdict r)))
                          (when (:reason r) (str "[" (name (:reason r)) "]"))
                          "\t" (:host/name (:entity r))
                          "\t" (or (:detail r) (:why r)))))
          (when (seq bad-hosts)
            (if (some #(= :refused (:verdict %)) bad-hosts)
              (refuse! (str (count bad-hosts) " host behaviour(s) could not be "
                            "re-measured. Every page check below rests on them."))
              (die! 1 (str "FAIL\t" (count bad-hosts)
                           " host behaviour(s) have changed. The page checks "
                           "below rested on the old behaviour, so they are not "
                           "reported."))))
          (p/let [selfs (p/all [(self-test-nonexistent-law)
                                (self-test-repealed-law repealed)
                                (self-test-title probe probe-chrome)
                                (self-test-not-found probe probe-chrome)
                                (self-test-redirect redirecting probe-chrome)
                                (self-test-text probe probe-chrome)
                                (self-test-chrome-needle probe probe-chrome)
                                (self-test-blind-host probe-chrome)
                                (self-test-charset probe probe-chrome)])]
            (let [selfs (vec selfs)
                  bad (filterv #(not (:ok %)) selfs)]
              (doseq [s selfs]
                (println (str "SELF-TEST\t" (if (:ok s) "ok" "BROKEN") "\t"
                              (or (:detail s) (:why s)))))
              (when (seq bad)
                (refuse! (str (count bad) " self-test(s) did not discriminate. "
                              "Nothing below would mean anything.")))
              (p/let [results (p/all (mapv (fn [e]
                                             (p/let [r (check e chrome-by-host blind-hosts)]
                                               (assoc r :entity e)))
                                           sourced))]
                (let [results (vec results)
                      by (fn [v] (filterv #(= v (:verdict %)) results))
                      passed (by :pass) failed (by :fail) refused (by :refused)
                      cov (coverage-findings entities sourced hosts)]
                  (println (str "SCANNED\t" (count results) "\tof " (count sourced)
                                " sourced entries in " facts-path))
                  (doseq [r results]
                    (println (str "  " (str/upper-case (name (:verdict r)))
                                  (when (:reason r) (str "[" (name (:reason r)) "]"))
                                  "\t" (:source/id (:entity r))
                                  "\t" (or (:detail r) (:why r)))))
                  (doseq [f cov] (println (str "  FAIL\tregister.coverage\t" f)))
                  (println (str "pass=" (count passed) " fail=" (count failed)
                                " refused=" (count refused)
                                " coverage-findings=" (count cov)))
                  (cond
                    (or (seq refused) (not= (count results) (count sourced)))
                    (refuse! (str (count refused) " source(s) could not be reached or carry "
                                  "no usable check. This run does not establish that the "
                                  "register is correct."))

                    (or (seq failed) (seq cov))
                    (die! 1 (str "FAIL\t" (count failed) " source(s) + " (count cov)
                                 " coverage finding(s)"))

                    :else
                    (die! 0 (str "OK\t" (count passed) " checks verified ("
                                 (count results) " sources + " (count host-results)
                                 " host behaviours)")))))))))))) 
