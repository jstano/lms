package com.stano.planner.engine.main.loader.forecaststructure

import com.stano.planner.engine.main.GenerateLaborDTO
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.repositories.KBIDAO
import com.stano.planner.engine.repositories.RevenueCenterDAO
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.RevenueCenter
import spock.lang.Specification

public class ForecastStructureLoaderTest extends Specification {

   void testLoad() {

      def propertyID = 100
      def kbi = new KBI(ID: 200)
      def kbis = [kbi]
      def revenueCenter = new RevenueCenter(ID: 400)
      def revenueCenters = [revenueCenter]
      def generateLaborDTO = new GenerateLaborDTO(propertyID: propertyID)
      def plannerModel = new PlannerModel()

      def property = new Property(ID: propertyID)

      plannerModel.property = property

      def kbiDAO = Mock(KBIDAO)
      kbiDAO.findAllForProperty(property) >> kbis

      def revenueCenterDAO = Mock(RevenueCenterDAO)
      revenueCenterDAO.findAllForProperty(property) >> revenueCenters

      def forecastStructureLoader = new ForecastStructureLoader()
      forecastStructureLoader.kbiDAO = kbiDAO
      forecastStructureLoader.revenueCenterDAO = revenueCenterDAO

      when:
      forecastStructureLoader.load(generateLaborDTO, plannerModel)

      then:
      plannerModel.forecastStructure.kbis == kbis
      plannerModel.forecastStructure.kbis.contains(kbi)

      plannerModel.forecastStructure.revenueCenters == revenueCenters
      plannerModel.forecastStructure.revenueCenters.contains(revenueCenter)
   }
}
