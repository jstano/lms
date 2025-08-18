package com.stano.planner.engine.entities;

public record KBI(
   KbiId id,
   Property property,
   String name,
   String code,
   Unit unit
) {
   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }
}
