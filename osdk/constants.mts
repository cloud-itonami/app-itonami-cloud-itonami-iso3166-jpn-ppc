export const REPO_FULL_NAME = "cloud-itonami/app-itonami-cloud-itonami-iso3166-jpn-ppc" as const;
export const ONTOLOGY_RID = "ri.ontology.main.ontology.cloud-itonami-app-itonami-cloud-itonami-iso3166--v1" as const;
export const ONTOLOGY_NAMESPACE = "cloud.itonami.ppcdataprotectioncompliance" as const;
export const ONTOLOGY_API_NAME = "cloudItonamiAppItonamiCloudItonamiIso3166JpnPpc" as const;
export const ONTOLOGY_DISPLAY_NAME = "PPC Personal-Data Compliance Ontology" as const;
export const ONTOLOGY_SUMMARY = "Ontology for navigating APPI compliance obligations, data-breach notifications, and cross-border transfer restrictions for government contractors handling citizen personal data under the Personal Info" as const;
export const INTERFACE_API_NAME = "DomainGovernedArtifact" as const;
export const SDK_PACKAGE_NAME = "@itonami/ppc-data-protection-compliance-osdk/1" as const;
export const GREEN_CROSS_ADR = "ADR-2608130100" as const;
export const CREDENTIAL_CARDS_ADR = "ADR-0093" as const;
export const RESERVED_YATAVERSE_PORT = 8788 as const;

export const EXECUTION_MODES = ["VALIDATE_ONLY", "VALIDATE_AND_EXECUTE"] as const;
export type ExecutionMode = (typeof EXECUTION_MODES)[number];

export const GOVERNANCE_STATUSES = ["admitted", "passed", "recorded", "blocked"] as const;
export type GovernanceStatus = (typeof GOVERNANCE_STATUSES)[number];

export const OBJECT_TYPE_PRIMARY_KEYS = {
  "ComplianceObligation": "entityId",
  "DataBreachNotification": "entityId",
  "CrossBorderTransferAssessment": "entityId",
  "ComplianceGovernor": "entityId",
  "AuditLedgerEntry": "entityId",
  "ContractorEngagement": "entityId"
} as const;
export const ACTION_BINDINGS = {
  "file-breach-notification": {
    "objectType": "DataBreachNotification",
    "primaryKey": "entityId"
  },
  "conduct-transfer-assessment": {
    "objectType": "CrossBorderTransferAssessment",
    "primaryKey": "entityId"
  },
  "register-compliance-obligation": {
    "objectType": "ComplianceObligation",
    "primaryKey": "entityId"
  },
  "assign-compliance-governor": {
    "objectType": "ComplianceGovernor",
    "primaryKey": "entityId"
  },
  "seal-audit-ledger-entry": {
    "objectType": "AuditLedgerEntry",
    "primaryKey": "entityId"
  },
  "activate-contractor-engagement": {
    "objectType": "ContractorEngagement",
    "primaryKey": "entityId"
  }
} as const;
export type ActionApiName = keyof typeof ACTION_BINDINGS;
