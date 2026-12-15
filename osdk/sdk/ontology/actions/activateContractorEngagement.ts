import type {
  ActionDefinition,
  ActionMetadata,
  ActionParam,
  ActionReturnTypeForOptions,
  ApplyActionOptions,
  ApplyBatchActionOptions,
} from '@osdk/client';
import { $osdkMetadata } from '../../OntologyMetadata.js';

export namespace activateContractorEngagement {
  // Represents the definition of the parameters for the action
  export type ParamsDefinition = {
    contractorName: {
      displayName: 'ContractorName';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    contractValue: {
      displayName: 'ContractValue';
      multiplicity: false;
      nullable: false;
      type: 'double';
    };
    createdAt: {
      displayName: 'CreatedAt';
      multiplicity: false;
      nullable: false;
      type: 'timestamp';
    };
    egressPermitted: {
      displayName: 'EgressPermitted';
      multiplicity: false;
      nullable: false;
      type: 'boolean';
    };
    endDate: {
      displayName: 'EndDate';
      multiplicity: false;
      nullable: true;
      type: 'timestamp';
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
    isActive: {
      displayName: 'IsActive';
      multiplicity: false;
      nullable: true;
      type: 'boolean';
    };
    serviceScope: {
      displayName: 'ServiceScope';
      multiplicity: false;
      nullable: false;
      type: 'string';
    };
    startDate: {
      displayName: 'StartDate';
      multiplicity: false;
      nullable: true;
      type: 'timestamp';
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
  };

  /**
   * Activates a contractor engagement, making associated obligations and assessments available for tracking.
   */
  export interface Params {
    readonly contractorName: ActionParam.PrimitiveType<'string'>;

    readonly contractValue: ActionParam.PrimitiveType<'double'>;

    readonly createdAt: ActionParam.PrimitiveType<'timestamp'>;

    readonly egressPermitted: ActionParam.PrimitiveType<'boolean'>;

    readonly endDate?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly entityId: ActionParam.PrimitiveType<'string'>;

    readonly executionMode: ActionParam.PrimitiveType<'string'>;

    readonly governanceStatus: ActionParam.PrimitiveType<'string'>;

    readonly isActive?: ActionParam.PrimitiveType<'boolean'> | null;

    readonly serviceScope: ActionParam.PrimitiveType<'string'>;

    readonly startDate?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly updatedAt?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly validationDigest: ActionParam.PrimitiveType<'string'>;
  }

  // Represents a fqn of the action
  export interface Signatures {
    /**
     * Activates a contractor engagement, making associated obligations and assessments available for tracking.
     */
    applyAction<OP extends ApplyActionOptions>(
      args: activateContractorEngagement.Params,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;

    batchApplyAction<OP extends ApplyBatchActionOptions>(
      args: ReadonlyArray<activateContractorEngagement.Params>,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;
  }
}

/**
 * Activates a contractor engagement, making associated obligations and assessments available for tracking.
 *
 * **Note on null values:** _For optional parameters, explicitly providing a null value instead of undefined
 * can change the behavior of the applied action. If prefills are configured, null prevents them
 * from being applied. If a parameter modifies an object's property, null will clear the data from
 * the object, whereas undefined would not modify that property._
 * @param {ActionParam.PrimitiveType<"string">} contractorName
 * @param {ActionParam.PrimitiveType<"double">} contractValue
 * @param {ActionParam.PrimitiveType<"timestamp">} createdAt
 * @param {ActionParam.PrimitiveType<"boolean">} egressPermitted
 * @param {ActionParam.PrimitiveType<"timestamp">} [endDate]
 * @param {ActionParam.PrimitiveType<"string">} entityId
 * @param {ActionParam.PrimitiveType<"string">} executionMode
 * @param {ActionParam.PrimitiveType<"string">} governanceStatus
 * @param {ActionParam.PrimitiveType<"boolean">} [isActive]
 * @param {ActionParam.PrimitiveType<"string">} serviceScope
 * @param {ActionParam.PrimitiveType<"timestamp">} [startDate]
 * @param {ActionParam.PrimitiveType<"timestamp">} [updatedAt]
 * @param {ActionParam.PrimitiveType<"string">} validationDigest
 */
export interface activateContractorEngagement extends ActionDefinition<activateContractorEngagement.Signatures> {
  __DefinitionMetadata?: {
    apiName: 'activateContractorEngagement';
    description: 'Activates a contractor engagement, making associated obligations and assessments available for tracking.';
    displayName: 'Activate Contractor Engagement';
    modifiedEntities: {
      ContractorEngagement: {
        created: true;
        modified: false;
      };
    };
    parameters: activateContractorEngagement.ParamsDefinition;
    rid: 'ri.action.activate-contractor-engagement';
    status: 'ACTIVE';
    type: 'action';
    unsanitizedApiName: 'activate-contractor-engagement';

    signatures: activateContractorEngagement.Signatures;
  };
  apiName: 'activateContractorEngagement';
  type: 'action';
  unsanitizedApiName: 'activate-contractor-engagement';
  osdkMetadata: typeof $osdkMetadata;
}

export const activateContractorEngagement: activateContractorEngagement = {
  apiName: 'activateContractorEngagement',
  type: 'action',
  unsanitizedApiName: 'activate-contractor-engagement',
  osdkMetadata: $osdkMetadata,
};
