package ca.gc.aafc.seqdb.api.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.gc.aafc.seqdb.api.SequenceModuleBaseIT;
import ca.gc.aafc.seqdb.api.config.SequenceVocabularyConfiguration;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisResult;
import ca.gc.aafc.seqdb.api.entities.SequenceControlledVocabulary;
import ca.gc.aafc.seqdb.api.testsupport.factories.MolecularAnalysisResultFactory;
import ca.gc.aafc.seqdb.api.testsupport.fixtures.MolecularAnalysisResultFixture;
import jakarta.validation.ValidationException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MolecularAnalysisResultTabularValidationIT extends SequenceModuleBaseIT {

  @BeforeEach
  public void defineColumns() {
    SequenceControlledVocabulary vocabulary = sequenceControlledVocabularyService.findOne(
      SequenceVocabularyConfiguration.MOLECULAR_ANALYSIS_TABULAR_RESULT_VOCAB_UUID, SequenceControlledVocabulary.class);
    MolecularAnalysisResultFixture.newTabularResultColumns(vocabulary)
      .forEach(sequenceControlledVocabularyItemService::create);
  }

  private MolecularAnalysisResult newResult(List<Map<String, Object>> records) {
    return MolecularAnalysisResultFactory.newMolecularAnalysisResult()
      .tabularResults(new MolecularAnalysisResult.TabularResults(records))
      .build();
  }

  @Test
  void definedColumnsWithValidValues_validationPasses() {
    Map<String, Object> rowWithNull = new HashMap<>();
    rowWithNull.put("record_id", "r2");
    rowWithNull.put("region", null);

    assertDoesNotThrow(() -> molecularAnalysisResultService.create(
      newResult(List.of(Map.of("record_id", "r1", "region", 1), rowWithNull))));
  }

  @Test
  void undefinedColumn_validationFails() {
    assertThrows(ValidationException.class, () -> molecularAnalysisResultService.create(
      newResult(List.of(Map.of("record_id", "r1", "not_defined", "x")))));
  }

  @Test
  void valueNotMatchingColumnType_validationFails() {
    assertThrows(ValidationException.class, () -> molecularAnalysisResultService.create(
      newResult(List.of(Map.of("record_id", "r1", "region", "abc")))));
  }

  @Test
  void noTabularResults_validationPasses() {
    assertDoesNotThrow(() -> molecularAnalysisResultService.create(
      MolecularAnalysisResultFactory.newMolecularAnalysisResult().build()));
  }
}
