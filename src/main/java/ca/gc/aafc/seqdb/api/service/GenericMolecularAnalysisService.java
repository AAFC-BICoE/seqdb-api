package ca.gc.aafc.seqdb.api.service;

import java.util.EnumSet;
import ca.gc.aafc.seqdb.api.dto.GenericMolecularAnalysisDto;
import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.validation.SmartValidator;

import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.service.MessageProducingService;
import ca.gc.aafc.seqdb.api.entities.GenericMolecularAnalysis;
import ca.gc.aafc.seqdb.api.validation.SequenceManagedAttributeValueValidatorGenericMolecularAnalysis;
import lombok.NonNull;

@Service
public class GenericMolecularAnalysisService extends MessageProducingService<GenericMolecularAnalysis> {

  public static final String MESSAGE_TYPENAME = GenericMolecularAnalysisDto.TYPENAME;

  private final SequenceManagedAttributeValueValidatorGenericMolecularAnalysis sequenceManagedAttributeValueValidator;

  public GenericMolecularAnalysisService(
    @NonNull BaseDAO baseDAO,
    @NonNull SequenceManagedAttributeValueValidatorGenericMolecularAnalysis sequenceManagedAttributeValueValidator,
    @NonNull SmartValidator sv,
    DinaEventPublisher<EntityChanged> eventPublisher) {
    // only updates matter: a new analysis is not embedded anywhere and it can't be deleted while it has items
    super(baseDAO, sv, MESSAGE_TYPENAME, EnumSet.of(DocumentOperationType.UPDATE), eventPublisher);

    this.sequenceManagedAttributeValueValidator = sequenceManagedAttributeValueValidator;
  }

  @Override
  protected void preCreate(GenericMolecularAnalysis entity) {
    entity.setUuid(UUID.randomUUID());
  }

  @Override
  public void validateBusinessRules(GenericMolecularAnalysis entity) {
    sequenceManagedAttributeValueValidator.validate(entity, entity.getManagedAttributes());
  }

}
