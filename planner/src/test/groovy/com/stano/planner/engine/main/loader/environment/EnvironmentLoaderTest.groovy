package com.stano.planner.engine.main.loader.environment

import com.stano.planner.engine.main.GenerateLaborDTO
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.repositories.EnvironmentDAO
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.Property
import spock.lang.Specification

public class EnvironmentLoaderTest extends Specification {

   void testLoad() {

      def generateLaborDTO = new GenerateLaborDTO(propertyID: 100)
      def plannerModel = new PlannerModel()
      def property = new Property(ID: 100)
      def environments = new Environments([], [])

      plannerModel.property = property

      def environmentDAO = Mock(EnvironmentDAO)
      environmentDAO.getEnvironments(property) >> environments

      def environmentLoader = new EnvironmentLoader()
      environmentLoader.environmentDAO = environmentDAO

      when:
      environmentLoader.load(generateLaborDTO, plannerModel)

      then:
      plannerModel.getEnvironments() == environments
   }
}
