package com.stano.planner.engine.workcontent.none

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.main.PlannerModel
import spock.lang.Specification

public class NoneGeneratorTest extends Specification {

   void testGenerate() {

      def job = Mock(Assignment);
      def plannerModel = Mock(PlannerModel)
      def plannerSettings = Mock(PlannerSettings)

      def noneGenerator = new NoneGenerator()

      when:
      noneGenerator.generate(job, plannerModel, plannerSettings)

      then:
      0 * job._
      0 * plannerModel._
      0 * plannerSettings._
   }
}
