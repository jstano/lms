package com.stano.planner.engine.entities;

import java.util.UUID;

public record KbiId(UUID value) {
   public static KbiId newId() {
      return new KbiId(UUID.randomUUID());
   }
}
