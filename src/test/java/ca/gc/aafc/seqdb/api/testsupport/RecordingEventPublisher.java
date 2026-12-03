package ca.gc.aafc.seqdb.api.testsupport;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import ca.gc.aafc.dina.messaging.DinaEventPublisher;
import ca.gc.aafc.dina.messaging.EntityChanged;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Keeps every published event in memory so tests can inspect them.
 */
public class RecordingEventPublisher implements DinaEventPublisher<EntityChanged> {

  private final List<EntityChanged> events = new CopyOnWriteArrayList<>();

  @TestConfiguration
  public static class Configuration {
    @Bean
    @Primary
    public RecordingEventPublisher recordingEventPublisher() {
      return new RecordingEventPublisher();
    }
  }

  @Override
  public void addEvent(EntityChanged event) {
    events.add(event);
  }

  public List<EntityChanged> getEvents() {
    return new ArrayList<>(events);
  }

  public List<EntityChanged> getEvents(String resourceType) {
    return events.stream().filter(e -> resourceType.equals(e.getResourceType())).toList();
  }

  public void clear() {
    events.clear();
  }
}
