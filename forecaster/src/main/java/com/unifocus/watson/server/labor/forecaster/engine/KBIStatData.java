package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.TDate;

public class KBIStatData implements Cloneable {

   /**
    * Create a KBIStatData object with the kbiID and date.
    */
   public KBIStatData(int kbiID, TDate date) {

      this.kbiID = kbiID;
      this.date = date;
   }

   public Object clone() {

      try {
         return (KBIStatData)super.clone();
      }
      catch (CloneNotSupportedException ex) {
         throw new InternalError(ex.toString());
      }
   }

   /**
    * Get the kbi id.
    */
   public int getKBIID() {

      return kbiID;
   }

   /**
    * Get the date.
    */
   public TDate getDate() {

      return date;
   }

   /**
    * Return true if any of the 4 slots has a value.
    */
   public boolean hasData() {

      if (estValue != null || fstValue != null || adjValue != null || actValue != null) {
         return true;
      }
      else {
         return false;
      }
   }

   /**
    * Get the estimated value.
    */
   public Double getEstValue() {

      if (estValue != null) {
         return new Double(estValue);
      }
      else {
         return null;
      }
   }

   /**
    * Get the forecasted value.
    */
   public Double getFstValue() {

      if (fstValue != null) {
         return new Double(fstValue);
      }
      else {
         return null;
      }
   }

   /**
    * Get the adjusted value.
    */
   public Double getAdjValue() {

      if (adjValue != null) {
         return new Double(adjValue);
      }
      else {
         return null;
      }
   }

   /**
    * Get the actual value.
    */
   public Double getActValue() {

      if (actValue != null) {
         return new Double(actValue);
      }
      else {
         return null;
      }
   }

   /**
    * Set the estimated value.
    */
   public void setEstValue(Double value) {

      if (value != null) {
         estValue = new Double(value);
      }
      else {
         estValue = null;
      }
   }

   /**
    * Set the forecasted value.
    */
   public void setFstValue(Double value) {

      if (value != null) {
         fstValue = new Double(value);
      }
      else {
         fstValue = null;
      }
   }

   /**
    * Set the adjusted value.
    */
   public void setAdjValue(Double value) {

      if (value != null) {
         adjValue = new Double(value);
      }
      else {
         adjValue = null;
      }
   }

   /**
    * Set the actual value.
    */
   public void setActValue(Double value) {

      if (value != null) {
         actValue = new Double(value);
      }
      else {
         actValue = null;
      }
   }

   public boolean isInDatabase() {

      return inDatabase;
   }

   public void setInDatabase(boolean inDatabase) {

      this.inDatabase = inDatabase;
   }

   public boolean isCalculated() {

      return calculated;
   }

   public void setCalculated(boolean calculated) {

      this.calculated = calculated;
   }

   /**
    * Return true if the kbi has been edited. This is simply a check of the
    * adjValue is different than the fstValue.
    */
   public boolean hasBeenEdited() {

      boolean result = false;

      if (fstValue != null && adjValue != null) {
         result = !fstValue.equals(adjValue);
      }

      return result;
   }

   /**
    * Return the value for the specified type.
    */
   public Double getValue(KBIStatType statType) {

      Double result = null;

      if (statType == KBIStatType.ESTIMATED) {
         result = estValue;
      }
      else if (statType == KBIStatType.FORECASTED) {
         result = fstValue;
      }
      else if (statType == KBIStatType.ADJUSTED) {
         result = adjValue;
      }
      else if (statType == KBIStatType.ACTUAL) {
         result = actValue;
      }

      if (result != null) {
         result = new Double(result);
      }

      return result;
   }

   /**
    * Set the value for the specified type.
    */
   public void setValue(KBIStatType statType, Double value) {

      if (value != null) {
         value = new Double(value);
      }

      if (statType == KBIStatType.ESTIMATED) {
         estValue = value;
      }
      else if (statType == KBIStatType.FORECASTED) {
         fstValue = value;
      }
      else if (statType == KBIStatType.ADJUSTED) {
         adjValue = value;
      }
      else if (statType == KBIStatType.ACTUAL) {
         actValue = value;
      }
   }

   public boolean valuesEqual(KBIStatData compareObject) {

      if (this == compareObject) {
         return true;
      }

      if (!areSame(actValue, compareObject.actValue)) {
         return false;
      }

      if (!areSame(adjValue, compareObject.adjValue)) {
         return false;
      }

      if (!areSame(estValue, compareObject.estValue)) {
         return false;
      }

      if (!areSame(fstValue, compareObject.fstValue)) {
         return false;
      }

      return true;
   }

   private boolean areSame(Double value1, Double value2) {

      if (value1 == null && value2 == null) {
         return true;
      }

      if (value1 == null || value2 == null) {
         return false;
      }

      return Math.round(value1 * 100.0) == Math.round(value2 * 100.0);
   }

   private int kbiID;
   private TDate date;
   private Double estValue;
   private Double fstValue;
   private Double adjValue;
   private Double actValue;
   private boolean inDatabase;
   private boolean calculated;
}
