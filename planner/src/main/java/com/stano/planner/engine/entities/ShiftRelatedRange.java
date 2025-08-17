package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class ShiftRelatedRange {
   private int id;
   private ShiftRelatedStandard shiftRelatedStandard;
   private int fromVolume;
   private int toVolume;
   private List<ShiftRelatedStandardValue> shiftRelatedStandardValues = new ArrayList<ShiftRelatedStandardValue>();

   public int getId() {
      return id;
   }

   public ShiftRelatedStandard getShiftRelatedStandard() {
      return shiftRelatedStandard;
   }

   public int getFromVolume() {
      return fromVolume;
   }

   public int getToVolume() {
      return toVolume;
   }

   public List<ShiftRelatedStandardValue> getShiftRelatedStandardValues() {
      return shiftRelatedStandardValues;
   }

   public boolean containsValue(int value) {

      return value >= fromVolume && value <= toVolume;
   }
}
