package ca.gc.aafc.seqdb.api.testsupport.fixtures;

import ca.gc.aafc.dina.vocabulary.TypedVocabularyElement;
import ca.gc.aafc.seqdb.api.dto.MolecularAnalysisResultDto;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisResult;
import ca.gc.aafc.seqdb.api.entities.SequenceControlledVocabulary;
import ca.gc.aafc.seqdb.api.entities.SequenceControlledVocabularyItem;
import ca.gc.aafc.seqdb.api.testsupport.factories.SequenceControlledVocabularyItemFactory;

import java.util.List;
import java.util.Map;

public class MolecularAnalysisResultFixture {

  public static final String GROUP = "aafc";

  public static MolecularAnalysisResultDto newMolecularAnalysisResult() {
    return MolecularAnalysisResultDto.builder()
      .group(GROUP)
      .createdBy("test-user")
      .tabularResults(new MolecularAnalysisResult.TabularResults(
        List.of(Map.of("record_id", "test-record", "region", 1))))
      .build();
  }

  /**
   * Columns (not persisted) matching the keys used by {@link #newMolecularAnalysisResult()}.
   */
  public static List<SequenceControlledVocabularyItem> newTabularResultColumns(SequenceControlledVocabulary vocabulary) {
    return List.of(
      newTabularResultColumn(vocabulary, "record_id", TypedVocabularyElement.VocabularyElementType.STRING),
      newTabularResultColumn(vocabulary, "region", TypedVocabularyElement.VocabularyElementType.INTEGER));
  }

  /**
   * Column (not persisted) of the molecular analysis tabular result vocabulary.
   * The key is generated from the name when the item is created.
   */
  public static SequenceControlledVocabularyItem newTabularResultColumn(SequenceControlledVocabulary vocabulary,
                                                                        String name,
                                                                        TypedVocabularyElement.VocabularyElementType type) {
    return SequenceControlledVocabularyItemFactory.newSequenceControlledVocabularyItem()
      .name(name)
      .dinaComponent(null)
      .vocabularyElementType(type)
      .acceptedValues(null)
      .controlledVocabulary(vocabulary)
      .build();
  }
}
