package ca.gc.aafc.seqdb.api.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import ca.gc.aafc.dina.messaging.EntityChanged;
import ca.gc.aafc.seqdb.api.SequenceModuleBaseIT;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisResult;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisRun;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisResultFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisRunFactory;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisRunItemFactory;
import ca.gc.aafc.seqdb.api.testsupport.RecordingEventPublisher;
import ca.gc.aafc.seqdb.api.dto.RunSummaryDto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(RecordingEventPublisher.Configuration.class)
public class MolecularAnalysisResultServiceIT extends SequenceModuleBaseIT {

  // more than the default page size (100) to make sure no run is dropped
  private static final int NUMBER_OF_RUNS = 105;

  @Autowired
  private RecordingEventPublisher eventPublisher;

  @BeforeEach
  public void clearEvents() {
    eventPublisher.clear();
  }

  @Test
  public void onUpdateResult_eventPublishedOncePerLinkedRun() {
    MolecularAnalysisResult result = MolecularAnalysisResultFactory
      .newMolecularAnalysisResult().build();
    molecularAnalysisResultService.create(result);

    Set<UUID> expectedRunUuids = new HashSet<>();
    for (int i = 0; i < NUMBER_OF_RUNS; i++) {
      MolecularAnalysisRun run = MolecularAnalysisRunFactory.newMolecularAnalysisRun().build();
      molecularAnalysisRunService.create(run);
      expectedRunUuids.add(run.getUuid());

      // 2 items on the same run must produce a single event
      for (int j = 0; j < 2; j++) {
        molecularAnalysisRunItemService.create(
          MolecularAnalysisRunItemFactory.newMolecularAnalysisRunItem(run).result(result).build());
      }
    }

    eventPublisher.clear();
    molecularAnalysisResultService.update(result);

    List<EntityChanged> events = eventPublisher.getEvents(RunSummaryDto.TYPENAME);
    assertEquals(NUMBER_OF_RUNS, events.size());
    assertEquals(expectedRunUuids,
      events.stream().map(EntityChanged::getUuid).collect(Collectors.toSet()));
  }
}
