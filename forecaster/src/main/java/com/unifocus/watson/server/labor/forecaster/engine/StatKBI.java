package com.unifocus.watson.server.labor.forecaster.engine;

import java.util.ArrayList;
import java.util.List;

public class StatKBI {

   /**
    * Create a new StatKBI object of the specified type.
    *
    * @param type
    */
   public StatKBI(StatKBIType type) {

      this.type = type;
   }

   /**
    * Create a new StatKBI object that represents a REGRESSION type.
    *
    * @param relatedKBIs
    */
   public StatKBI(List relatedKBIs) {

      this.type = StatKBIType.REGRESSION;
      this.relatedKBIs = relatedKBIs;
   }

   /**
    * Create a new StatKBI object that represents a TAES type.
    *
    * @param kbiId
    */
   public StatKBI(int kbiId) {

      this.type = StatKBIType.TAES;

      relatedKBIs.add(new StatRelatedKBI(kbiId, StatOpType.INDEPENDENT));
   }

   /**
    * Get the type of the Stat KBI object.
    *
    * @return
    */
   public StatKBIType getType() {

      return type;
   }

   /**
    * Set the type of the Stat KBI.
    *
    * @param value
    */
   public void setType(StatKBIType value) {

      type = value;
   }

   /**
    * Get the list of related KBIs. If the type == PAST_AVERAGE the list
    * will only contain a single item.
    *
    * @return
    */
   public List getRelatedKBIs() {

      return relatedKBIs;
   }

   /**
    * Set the list of related KBIs.
    *
    * @param value
    */
   public void setRelatedKBIs(List value) {

      relatedKBIs = value;
   }

   /**
    * Add the related KBI.
    *
    * @param kbi
    */
   public void addRelatedKBI(StatRelatedKBI kbi) {

      relatedKBIs.add(kbi);
   }

   /**
    * Clear the list of related KBIs.
    */
   public void clearRelatedKBIs() {

      relatedKBIs.clear();
   }

   /**
    * Get the number of data points to use if the type == PAST_AVERAGE.
    * This is unused for REGRESSION types.
    *
    * @return
    */
   public int getNumberDataPoints() {

      return numberDataPoints;
   }

   /**
    * Set the number of data points to use if the type == PAST_AVERAGE.
    *
    * @param value
    */
   public void setNumberDataPoints(int value) {

      numberDataPoints = value;
   }

   private StatKBIType type;
   private List relatedKBIs = new ArrayList();
   private int numberDataPoints;
}
