package ca.gc.aafc.seqdb.api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.dina.messaging.message.DocumentOperationType;
import ca.gc.aafc.seqdb.api.SequenceModuleBaseIT;
import ca.gc.aafc.seqdb.api.dto.GenericMolecularAnalysisDto;
import ca.gc.aafc.seqdb.api.dto.GenericMolecularAnalysisItemDto;
import ca.gc.aafc.seqdb.api.dto.QualityControlDto;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisResultDto;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunDto;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisRunItemDto;
import ca.gc.aafc.seqdb.api.dto.RunSummaryDto;
import ca.gc.aafc.seqdb.api.entities.GenericMolecularAnalysis;
import ca.gc.aafc.seqdb.api.entities.GenericMolecularAnalysisItem;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisResult;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisRun;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisRunItem;
import ca.gc.aafc.seqdb.api.entities.QualityControl;
import ca.gc.aafc.seqdb.api.testsupport.RecordingEventPublisher;
import ca.gc.aafc.seqdb.api.testsupport.factories.GenericMolecularAnalysisFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.GenericMolecularAnalysisItemFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisResultFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisRunFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisRunItemFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.QualityControlFactory;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies the events required to keep the molecular analysis run item search index up to date.
 */
@Import(RecordingEventPublisher.Configuration.class)
public class MolecularAnalysisIndexingEventIT extends SequenceModuleBaseIT {

  @Autowired
  private RecordingEventPublisher eventPublisher;

  private MolecularAnalysisRun run;
  private MolecularAnalysisRunItem runItem;

  @BeforeEach
  public void setup() {
    run = MolecularAnalysisRunFactory.newMolecularAnalysisRun().build();
    molecularAnalysisRunService.create(run);
    runItem = MolecularAnalysisRunItemFactory.newMolecularAnalysisRunItem(run).build();
    molecularAnalysisRunItemService.create(runItem);
    eventPublisher.clear();
  }

  @Test
  public void onRunItemChange_itemAndRunSummaryEventsPublished() {
    molecularAnalysisRunItemService.update(runItem);
    assertEvents(
      event(DocumentOperationType.UPDATE, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()),
      event(DocumentOperationType.UPDATE, RunSummaryDto.TYPENAME, run.getUuid()));

    molecularAnalysisRunItemService.delete(runItem);
    assertEvents(
      event(DocumentOperationType.DELETE, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()),
      event(DocumentOperationType.UPDATE, RunSummaryDto.TYPENAME, run.getUuid()));
  }

  @Test
  public void onRunUpdate_runAndRunSummaryEventsPublished() {
    molecularAnalysisRunService.update(run);
    assertEvents(
      event(DocumentOperationType.UPDATE, MolecularAnalysisRunDto.TYPENAME, run.getUuid()),
      event(DocumentOperationType.UPDATE, RunSummaryDto.TYPENAME, run.getUuid()));
  }

  @Test
  public void onResultUpdate_resultEventPublished() {
    MolecularAnalysisResult result = MolecularAnalysisResultFactory.newMolecularAnalysisResult().build();
    molecularAnalysisResultService.create(result);
    assertEvents();

    molecularAnalysisResultService.update(result);
    assertEvents(event(DocumentOperationType.UPDATE, MolecularAnalysisResultDto.TYPENAME, result.getUuid()));
  }

  @Test
  public void onQualityControlChange_runItemRefreshPublished() {
    QualityControl qc = QualityControlFactory.newQualityControl().molecularAnalysisRunItem(runItem).build();
    qualityControlService.create(qc);
    assertEvents(event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));

    qualityControlService.update(qc);
    assertEvents(
      event(DocumentOperationType.UPDATE, QualityControlDto.TYPENAME, qc.getUuid()),
      event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));

    qualityControlService.delete(qc);
    assertEvents(event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));
  }

  @Test
  public void onGenericAnalysisItemChange_runItemAndMaterialSampleRefreshPublished() {
    GenericMolecularAnalysis analysis = GenericMolecularAnalysisFactory.newGenericMolecularAnalysis().build();
    genericMolecularAnalysisService.create(analysis);
    assertEvents();

    UUID materialSampleUuid = UUID.randomUUID();
    GenericMolecularAnalysisItem item = GenericMolecularAnalysisItemFactory
      .newMolecularAnalysisRunItem(analysis)
      .molecularAnalysisRunItem(runItem)
      .materialSample(materialSampleUuid)
      .build();
    genericMolecularAnalysisItemService.create(item);
    assertEvents(
      event(DocumentOperationType.REFRESH, "material-sample", materialSampleUuid),
      event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));

    genericMolecularAnalysisItemService.update(item);
    assertEvents(
      event(DocumentOperationType.UPDATE, GenericMolecularAnalysisItemDto.TYPENAME, item.getUuid()),
      event(DocumentOperationType.REFRESH, "material-sample", materialSampleUuid),
      event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));

    genericMolecularAnalysisItemService.delete(item);
    assertEvents(
      event(DocumentOperationType.REFRESH, "material-sample", materialSampleUuid),
      event(DocumentOperationType.REFRESH, MolecularAnalysisRunItemDto.TYPENAME, runItem.getUuid()));

    genericMolecularAnalysisService.update(analysis);
    assertEvents(event(DocumentOperationType.UPDATE, GenericMolecularAnalysisDto.TYPENAME, analysis.getUuid()));
  }

  private static EntityChanged event(DocumentOperationType op, String resourceType, UUID uuid) {
    return EntityChanged.builder().op(op).resourceType(resourceType).uuid(uuid).build();
  }

  /**
   * Asserts the events published since the last call, ignoring order.
   */
  private void assertEvents(EntityChanged... expected) {
    assertEquals(Set.of(expected), Set.copyOf(eventPublisher.getEvents()));
    eventPublisher.clear();
  }
}
