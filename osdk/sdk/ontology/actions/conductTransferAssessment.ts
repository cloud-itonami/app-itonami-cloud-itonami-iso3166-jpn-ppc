import type {
  ActionDefinition,
  ActionMetadata,
  ActionParam,
  ActionReturnTypeForOptions,
  ApplyActionOptions,
  ApplyBatchActionOptions,
} from '@osdk/client';
import { $osdkMetadata } from '../../OntologyMetadata.js';

export namespace conductTransferAssessment {
  // Represents the definition of the parameters for the action
  export type ParamsDefinition = {
    assessmentDate: {
      displayName: 'AssessmentDate';
      multiplicity: false;
      nullable: true;
      type: 'timestamp';
    };
    createdAt: {
      displayName: 'CreatedAt';
      multiplicity: false;
      nullable: false;
      type: 'timestamp';
    };
    dataCategories: {
      displayName: 'DataCategories';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    destinationCountry: {
      displayName: 'DestinationCountry';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    egressPermitted: {
      displayName: 'EgressPermitted';
      multiplicity: false;
      nullable: false;
      type: 'boolean';
    };
    entityId: {
      displayName: 'EntityId';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    executionMode: {
      displayName: 'ExecutionMode';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    governanceStatus: {
      displayName: 'GovernanceStatus';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    riskScore: {
      displayName: 'RiskScore';
      multiplicity: false;
      nullable: true;
      type: 'double';
    };
    transferVolume: {
      displayName: 'TransferVolume';
      multiplicity: false;
      nullable: true;
      type: 'integer';
    };
    updatedAt: {
      displayName: 'UpdatedAt';
      multiplicity: false;
      nullable: true;
      type: 'timestamp';
    };
    validationDigest: {
      displayName: 'ValidationDigest';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    vendorName: {
      displayName: 'VendorName';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
  };

  /**
   * Initiates a cross-border data-transfer risk assessment for a proposed foreign SaaS vendor engagement.
   */
  export interface Params {
    readonly assessmentDate?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly createdAt: ActionParam.PrimitiveType<'timestamp'>;

    readonly dataCategories: ActionParam.PrimitiveType<'string'>;

    readonly destinationCountry: ActionParam.PrimitiveType<'string'>;

    readonly egressPermitted: ActionParam.PrimitiveType<'boolean'>;

    readonly entityId: ActionParam.PrimitiveType<'string'>;

    readonly executionMode: ActionParam.PrimitiveType<'string'>;

    readonly governanceStatus: ActionParam.PrimitiveType<'string'>;

    readonly riskScore?: ActionParam.PrimitiveType<'double'> | null;

    readonly transferVolume?: ActionParam.PrimitiveType<'integer'> | null;

    readonly updatedAt?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly validationDigest: ActionParam.PrimitiveType<'string'>;

    readonly vendorName: ActionParam.PrimitiveType<'string'>;
  }

  // Represents a fqn of the action
  export interface Signatures {
    /**
     * Initiates a cross-border data-transfer risk assessment for a proposed foreign SaaS vendor engagement.
     */
    applyAction<OP extends ApplyActionOptions>(
      args: conductTransferAssessment.Params,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;

    batchApplyAction<OP extends ApplyBatchActionOptions>(
      args: ReadonlyArray<conductTransferAssessment.Params>,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;
  }
}

/**
 * Initiates a cross-border data-transfer risk assessment for a proposed foreign SaaS vendor engagement.
 *
 * **Note on null values:** _For optional parameters, explicitly providing a null value instead of undefined
 * can change the behavior of the applied action. If prefills are configured, null prevents them
 * from being applied. If a parameter modifies an object's property, null will clear the data from
 * the object, whereas undefined would not modify that property._
 * @param {ActionParam.PrimitiveType<"timestamp">} [assessmentDate]
 * @param {ActionParam.PrimitiveType<"timestamp">} createdAt
 * @param {ActionParam.PrimitiveType<"string">} dataCategories
 * @param {ActionParam.PrimitiveType<"string">} destinationCountry
 * @param {ActionParam.PrimitiveType<"boolean">} egressPermitted
 * @param {ActionParam.PrimitiveType<"string">} entityId
 * @param {ActionParam.PrimitiveType<"string">} executionMode
 * @param {ActionParam.PrimitiveType<"string">} governanceStatus
 * @param {ActionParam.PrimitiveType<"double">} [riskScore]
 * @param {ActionParam.PrimitiveType<"integer">} [transferVolume]
 * @param {ActionParam.PrimitiveType<"timestamp">} [updatedAt]
 * @param {ActionParam.PrimitiveType<"string">} validationDigest
 * @param {ActionParam.PrimitiveType<"string">} vendorName
 */
export interface conductTransferAssessment extends ActionDefinition<conductTransferAssessment.Signatures> {
  __DefinitionMetadata?: {
    apiName: 'conductTransferAssessment';
    description: 'Initiates a cross-border data-transfer risk assessment for a proposed foreign SaaS vendor engagement.';
    displayName: 'Conduct Transfer Assessment';
    modifiedEntities: {
      CrossBorderTransferAssessment: {
        created: true;
        modified: false;
      };
    };
    parameters: conductTransferAssessment.ParamsDefinition;
    rid: 'ri.action.conduct-transfer-assessment';
    status: 'ACTIVE';
    type: 'action';
    unsanitizedApiName: 'conduct-transfer-assessment';

    signatures: conductTransferAssessment.Signatures;
  };
  apiName: 'conductTransferAssessment';
  type: 'action';
  unsanitizedApiName: 'conduct-transfer-assessment';
  osdkMetadata: typeof $osdkMetadata;
}

export const conductTransferAssessment: conductTransferAssessment = {
  apiName: 'conductTransferAssessment',
  type: 'action',
  unsanitizedApiName: 'conduct-transfer-assessment',
  osdkMetadata: $osdkMetadata,
};
