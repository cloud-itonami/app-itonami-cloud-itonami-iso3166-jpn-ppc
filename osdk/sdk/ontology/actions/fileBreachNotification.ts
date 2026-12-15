import type {
  ActionDefinition,
  ActionMetadata,
  ActionParam,
  ActionReturnTypeForOptions,
  ApplyActionOptions,
  ApplyBatchActionOptions,
} from '@osdk/client';
import { $osdkMetadata } from '../../OntologyMetadata.js';

export namespace fileBreachNotification {
  // Represents the definition of the parameters for the action
  export type ParamsDefinition = {
    affectedDataSubjectCount: {
      displayName: 'AffectedDataSubjectCount';
      multiplicity: false;
      nullable: false;
      type: 'integer';
    };
    breachDate: {
      displayName: 'BreachDate';
      multiplicity: false;
      nullable: false;
      type: 'timestamp';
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
    isCrossBorder: {
      displayName: 'IsCrossBorder';
      multiplicity: false;
      nullable: true;
      type: 'boolean';
    };
    notificationChannel: {
      displayName: 'NotificationChannel';
      multiplicity: false;
      nullable: true;
      type: 'string';
    };
    notificationDate: {
      displayName: 'NotificationDate';
      multiplicity: false;
      nullable: false;
      type: 'timestamp';
    };
    status: {
      displayName: 'Status';
      multiplicity: false;
      nullable: true;
      type: 'string';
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
   * Creates and submits a formal data-breach notification to the PPC, recording breach details and affected data subjects.
   */
  export interface Params {
    readonly affectedDataSubjectCount: ActionParam.PrimitiveType<'integer'>;

    readonly breachDate: ActionParam.PrimitiveType<'timestamp'>;

    readonly createdAt: ActionParam.PrimitiveType<'timestamp'>;

    readonly egressPermitted: ActionParam.PrimitiveType<'boolean'>;

    readonly entityId: ActionParam.PrimitiveType<'string'>;

    readonly executionMode: ActionParam.PrimitiveType<'string'>;

    readonly governanceStatus: ActionParam.PrimitiveType<'string'>;

    readonly isCrossBorder?: ActionParam.PrimitiveType<'boolean'> | null;

    readonly notificationChannel?: ActionParam.PrimitiveType<'string'> | null;

    readonly notificationDate: ActionParam.PrimitiveType<'timestamp'>;

    readonly status?: ActionParam.PrimitiveType<'string'> | null;

    readonly updatedAt?: ActionParam.PrimitiveType<'timestamp'> | null;

    readonly validationDigest: ActionParam.PrimitiveType<'string'>;
  }

  // Represents a fqn of the action
  export interface Signatures {
    /**
     * Creates and submits a formal data-breach notification to the PPC, recording breach details and affected data subjects.
     */
    applyAction<OP extends ApplyActionOptions>(
      args: fileBreachNotification.Params,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;

    batchApplyAction<OP extends ApplyBatchActionOptions>(
      args: ReadonlyArray<fileBreachNotification.Params>,
      options?: OP,
    ): Promise<ActionReturnTypeForOptions<OP>>;
  }
}

/**
 * Creates and submits a formal data-breach notification to the PPC, recording breach details and affected data subjects.
 *
 * **Note on null values:** _For optional parameters, explicitly providing a null value instead of undefined
 * can change the behavior of the applied action. If prefills are configured, null prevents them
 * from being applied. If a parameter modifies an object's property, null will clear the data from
 * the object, whereas undefined would not modify that property._
 * @param {ActionParam.PrimitiveType<"integer">} affectedDataSubjectCount
 * @param {ActionParam.PrimitiveType<"timestamp">} breachDate
 * @param {ActionParam.PrimitiveType<"timestamp">} createdAt
 * @param {ActionParam.PrimitiveType<"boolean">} egressPermitted
 * @param {ActionParam.PrimitiveType<"string">} entityId
 * @param {ActionParam.PrimitiveType<"string">} executionMode
 * @param {ActionParam.PrimitiveType<"string">} governanceStatus
 * @param {ActionParam.PrimitiveType<"boolean">} [isCrossBorder]
 * @param {ActionParam.PrimitiveType<"string">} [notificationChannel]
 * @param {ActionParam.PrimitiveType<"timestamp">} notificationDate
 * @param {ActionParam.PrimitiveType<"string">} [status]
 * @param {ActionParam.PrimitiveType<"timestamp">} [updatedAt]
 * @param {ActionParam.PrimitiveType<"string">} validationDigest
 */
export interface fileBreachNotification extends ActionDefinition<fileBreachNotification.Signatures> {
  __DefinitionMetadata?: {
    apiName: 'fileBreachNotification';
    description: 'Creates and submits a formal data-breach notification to the PPC, recording breach details and affected data subjects.';
    displayName: 'File Breach Notification';
    modifiedEntities: {
      DataBreachNotification: {
        created: true;
        modified: false;
      };
    };
    parameters: fileBreachNotification.ParamsDefinition;
    rid: 'ri.action.file-breach-notification';
    status: 'ACTIVE';
    type: 'action';
    unsanitizedApiName: 'file-breach-notification';

    signatures: fileBreachNotification.Signatures;
  };
  apiName: 'fileBreachNotification';
  type: 'action';
  unsanitizedApiName: 'file-breach-notification';
  osdkMetadata: typeof $osdkMetadata;
}

export const fileBreachNotification: fileBreachNotification = {
  apiName: 'fileBreachNotification',
  type: 'action',
  unsanitizedApiName: 'file-breach-notification',
  osdkMetadata: $osdkMetadata,
};
