import type { PropertyDef as $PropertyDef } from '@osdk/client';
import { $osdkMetadata } from '../../OntologyMetadata.js';
import type { $ExpectedClientVersion } from '../../OntologyMetadata.js';
import type { ContractorEngagement } from './ContractorEngagement.js';
import type { AuditLedgerEntry } from './AuditLedgerEntry.js';
import type {
  PropertyKeys as $PropertyKeys,
  ObjectTypeDefinition as $ObjectTypeDefinition,
  ObjectMetadata as $ObjectMetadata,
} from '@osdk/client';
import type {
  ObjectSet as $ObjectSet,
  Osdk as $Osdk,
  OsdkObject as $OsdkObject,
  PropertyValueWireToClient as $PropType,
  SingleLinkAccessor as $SingleLinkAccessor,
} from '@osdk/client';

export namespace ComplianceGovernor {
  export type PropertyKeys =
    | 'createdAt'
    | 'egressPermitted'
    | 'engagementEnd'
    | 'engagementStart'
    | 'entityId'
    | 'executionMode'
    | 'governanceStatus'
    | 'governorName'
    | 'isIndependent'
    | 'licenseNumber'
    | 'specialization'
    | 'updatedAt'
    | 'validationDigest';

  export interface Links {
    readonly engagements: $SingleLinkAccessor<ContractorEngagement>;
    readonly entries: AuditLedgerEntry.ObjectSet;
  }

  export interface Props {
    /**
     *   property status: active
     *
     *   display name: 'CreatedAt'
     */
    readonly createdAt: $PropType['timestamp'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'EgressPermitted'
     */
    readonly egressPermitted: $PropType['boolean'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'EngagementEnd'
     */
    readonly engagementEnd: $PropType['timestamp'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'EngagementStart'
     */
    readonly engagementStart: $PropType['timestamp'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'EntityId'
     */
    readonly entityId: $PropType['string'];
    /**
     *   property status: active
     *
     *   display name: 'ExecutionMode'
     */
    readonly executionMode: $PropType['string'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'GovernanceStatus'
     */
    readonly governanceStatus: $PropType['string'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'GovernorName'
     */
    readonly governorName: $PropType['string'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'IsIndependent'
     */
    readonly isIndependent: $PropType['boolean'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'LicenseNumber'
     */
    readonly licenseNumber: $PropType['string'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'Specialization'
     */
    readonly specialization: $PropType['string'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'UpdatedAt'
     */
    readonly updatedAt: $PropType['timestamp'] | undefined;
    /**
     *   property status: active
     *
     *   display name: 'ValidationDigest'
     */
    readonly validationDigest: $PropType['string'] | undefined;
  }
  export type StrictProps = Props;

  export interface ObjectSet extends $ObjectSet<ComplianceGovernor, ComplianceGovernor.ObjectSet> {}

  export type OsdkInstance<
    OPTIONS extends never | '$rid' = never,
    K extends keyof ComplianceGovernor.Props = keyof ComplianceGovernor.Props,
  > = $Osdk.Instance<ComplianceGovernor, OPTIONS, K>;

  /** @deprecated use OsdkInstance */
  export type OsdkObject<
    OPTIONS extends never | '$rid' = never,
    K extends keyof ComplianceGovernor.Props = keyof ComplianceGovernor.Props,
  > = OsdkInstance<OPTIONS, K>;
}

export interface ComplianceGovernor extends $ObjectTypeDefinition {
  osdkMetadata: typeof $osdkMetadata;
  type: 'object';
  apiName: 'ComplianceGovernor';
  primaryKeyApiName: 'entityId';
  primaryKeyType: 'string';
  __DefinitionMetadata?: {
    objectSet: ComplianceGovernor.ObjectSet;
    props: ComplianceGovernor.Props;
    linksType: ComplianceGovernor.Links;
    strictProps: ComplianceGovernor.StrictProps;
    requiredProps: 'entityId';
    apiName: 'ComplianceGovernor';
    description: 'An independent data-protection compliance governor responsible for overseeing APPI adherence for a contractor engagement.';
    displayName: 'Compliance Governor';
    icon: {
      type: 'blueprint';
      color: '#2D72D2';
      name: 'cube';
    };
    implements: [];
    interfaceMap: {
      DomainGovernedArtifact: {};
    };
    inverseInterfaceMap: {
      DomainGovernedArtifact: {};
    };
    links: {
      engagements: $ObjectMetadata.Link<ContractorEngagement, false>;
      entries: $ObjectMetadata.Link<AuditLedgerEntry, true>;
    };
    pluralDisplayName: '';
    primaryKeyApiName: 'entityId';
    primaryKeyType: 'string';
    properties: {
      /**
       *   property status: active
       *
       *   display name: 'CreatedAt'
       */
      createdAt: $PropertyDef<'timestamp', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'EgressPermitted'
       */
      egressPermitted: $PropertyDef<'boolean', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'EngagementEnd'
       */
      engagementEnd: $PropertyDef<'timestamp', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'EngagementStart'
       */
      engagementStart: $PropertyDef<'timestamp', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'EntityId'
       */
      entityId: $PropertyDef<'string', 'non-nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'ExecutionMode'
       */
      executionMode: $PropertyDef<'string', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'GovernanceStatus'
       */
      governanceStatus: $PropertyDef<'string', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'GovernorName'
       */
      governorName: $PropertyDef<'string', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'IsIndependent'
       */
      isIndependent: $PropertyDef<'boolean', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'LicenseNumber'
       */
      licenseNumber: $PropertyDef<'string', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'Specialization'
       */
      specialization: $PropertyDef<'string', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'UpdatedAt'
       */
      updatedAt: $PropertyDef<'timestamp', 'nullable', 'single'>;
      /**
       *   property status: active
       *
       *   display name: 'ValidationDigest'
       */
      validationDigest: $PropertyDef<'string', 'nullable', 'single'>;
    };
    rid: 'ri.ComplianceGovernor';
    status: 'ACTIVE';
    titleProperty: 'entityId';
    type: 'object';
    visibility: undefined;
  };
}

export const ComplianceGovernor = {
  type: 'object',
  apiName: 'ComplianceGovernor',
  osdkMetadata: $osdkMetadata,
  primaryKeyApiName: 'entityId',
  primaryKeyType: 'string',
  internalDoNotUseMetadata: {
    rid: 'ri.ComplianceGovernor',
  },
} satisfies ComplianceGovernor & { internalDoNotUseMetadata: { rid: string } } as ComplianceGovernor;
