package ca.gc.aafc.seqdb.api.entities;

import ca.gc.aafc.dina.entity.ControlledVocabulary;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity(name = "controlled_vocabulary")
@SuperBuilder
@NoArgsConstructor
public class SequenceControlledVocabulary extends ControlledVocabulary {

}
