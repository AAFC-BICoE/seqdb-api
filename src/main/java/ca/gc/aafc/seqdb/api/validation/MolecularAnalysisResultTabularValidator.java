package ca.gc.aafc.seqdb.api.validation;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.inject.Named;
import lombok.NonNull;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ca.gc.aafc.dina.entity.ControlledVocabulary;
import ca.gc.aafc.dina.validation.BaseControlledVocabularyValueValidator;
import ca.gc.aafc.dina.validation.ValidationErrorsHelper;
import ca.gc.aafc.seqdb.api.config.SequenceVocabularyConfiguration;
import ca.gc.aafc.seqdb.api.entities.MolecularAnalysisResult;
import ca.gc.aafc.seqdb.api.entities.SequenceControlledVocabulary;
import ca.gc.aafc.seqdb.api.entities.SequenceControlledVocabularyItem;
import ca.gc.aafc.seqdb.api.service.SequenceControlledVocabularyItemService;
import ca.gc.aafc.seqdb.api.service.SequenceControlledVocabularyService;

/**
 * Validates the columns (keys) and cell values of {@link MolecularAnalysisResult.TabularResults} against the
 * items of the controlled vocabulary identified by {@link SequenceVocabularyConfiguration#MOLECULAR_ANALYSIS_TABULAR_RESULT_VOCAB_UUID}.
 * The definitions are loaded from the database with a single query per validation.
 */
@Component
public class MolecularAnalysisResultTabularValidator
  extends BaseControlledVocabularyValueValidator<SequenceControlledVocabularyItem> {

  private final SequenceControlledVocabularyService vocabularyService;

  public MolecularAnalysisResultTabularValidator(
    @Named("validationMessageSource") MessageSource messageSource,
    @NonNull SequenceControlledVocabularyService vocabularyService,
    @NonNull SequenceControlledVocabularyItemService vocabularyItemService) {
    super(messageSource, vocabularyItemService);
    this.vocabularyService = vocabularyService;
  }

  public void validate(MolecularAnalysisResult result) {
    MolecularAnalysisResult.TabularResults tabularResults = result.getTabularResults();
    if (tabularResults == null || tabularResults.records() == null || tabularResults.records().isEmpty()) {
      return;
    }

    Errors errors = ValidationErrorsHelper.newErrorsObject(result);

    SequenceControlledVocabulary vocab = vocabularyService.findOne(
      SequenceVocabularyConfiguration.MOLECULAR_ANALYSIS_TABULAR_RESULT_VOCAB_UUID, SequenceControlledVocabulary.class);
    if (vocab == null || ControlledVocabulary.ControlledVocabularyClass.QUALIFIED_VALUE != vocab.getVocabClass()) {
      errors.reject(CONTROLLED_VOCABULARY_INVALID_KEY,
        getMessageForKey(CONTROLLED_VOCABULARY_INVALID_KEY,
          SequenceVocabularyConfiguration.MOLECULAR_ANALYSIS_TABULAR_RESULT_VOCAB_UUID));
      ValidationErrorsHelper.errorsToValidationException(errors);
      return;
    }

    List<Map<String, Object>> records = tabularResults.records();
    Set<String> columnKeys = records.stream()
      .flatMap(record -> record.keySet().stream())
      .collect(Collectors.toCollection(LinkedHashSet::new));

    Map<String, SequenceControlledVocabularyItem> itemsByKey = vocabItemService
      .findAllByKeys(columnKeys, vocab.getUuid(), null).stream()
      .collect(Collectors.toMap(SequenceControlledVocabularyItem::getKey, Function.identity()));

    columnKeys.stream()
      .filter(key -> !itemsByKey.containsKey(key))
      .forEach(key -> errors.reject(CONTROLLED_VOCABULARY_ITEM_INVALID_KEY,
        getMessageForKey(CONTROLLED_VOCABULARY_ITEM_INVALID_KEY, key, vocab.getKey())));

    for (Map<String, Object> record : records) {
      record.forEach((key, value) -> {
        SequenceControlledVocabularyItem item = itemsByKey.get(key);
        // unknown keys are already reported and empty cells have nothing to validate
        if (item != null && value != null) {
          validateItem(item, value.toString(), errors);
        }
      });
    }

    ValidationErrorsHelper.errorsToValidationException(errors);
  }
}
