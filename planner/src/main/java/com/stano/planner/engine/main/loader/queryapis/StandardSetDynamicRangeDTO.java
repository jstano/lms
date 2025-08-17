package com.stano.planner.engine.main.loader.queryapis;

public class StandardSetDynamicRangeDTO {
   private final int kbiId;
   private final int fromValue;
   private final int toValue;
   private final int standardSetId;

   public StandardSetDynamicRangeDTO(int kbiId, int fromValue, int toValue, int standardSetId) {
      this.kbiId = kbiId;
      this.fromValue = fromValue;
      this.toValue = toValue;
      this.standardSetId = standardSetId;
   }

   public int getKbiId() {
      return kbiId;
   }

   public int getFromValue() {
      return fromValue;
   }

   public int getToValue() {
      return toValue;
   }

   public int getStandardSetId() {
      return standardSetId;
   }
}
