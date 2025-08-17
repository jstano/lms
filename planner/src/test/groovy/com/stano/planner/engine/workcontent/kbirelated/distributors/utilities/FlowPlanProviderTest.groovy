package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.KBILaborConfig
import com.stano.planner.engine.entities.KBISet
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate

class FlowPlanProviderTest extends Specification {

   EnvironmentData environmentData = new EnvironmentData()
   FlowPlanProvider flowPlanProvider = new FlowPlanProvider()
   FlowPlan actualFlowPlan = Mock(FlowPlan)
   FlowPlan forecastFlowPlan = Mock(FlowPlan)
   KBI kbi = Mock(KBI)
   KBILaborConfig kbiLaborConfig = new KBILaborConfig(actFlowPlan: actualFlowPlan, flowPlan: forecastFlowPlan, kbiSet: Mock(KBISet), kbi: kbi)
   StandardSet standardSet = new StandardSet(kbiSet: new KBISet())

   def "should return the envFlowPlan if it is not null even if the shiftRelatedStandard and KBI have flow plans defined"() {

      LocalDate shiftDate = LocalDate.of()
      FlowPlan standardFlowPlan = new FlowPlan(id: 1)
      FlowPlan envFlowPlan = new FlowPlan(id: 2)
      Environment environment = new Environment(id: 3)
      environmentData.add(kbi, shiftDate, environment)

      PlannerModel plannerModel = Mock(PlannerModel) {
         getPlannerMode() >> PlannerMode.STANDARD
         getEnvironmentData() >> environmentData
         getKBILaborConfigForKBI(kbi.getID()) >> Optional.of(kbiLaborConfig)
         getEnvFlowPlanForKBIAndEnvironment(kbi.getID(), environment.getID()) >> Optional.of(envFlowPlan)
      }

      GeneratorParameters generatorParameters = Mock(GeneratorParameters) {
         getShiftDate() >> shiftDate
      }
      generatorParameters.getPlannerModel() >> plannerModel

      ShiftRelatedStandard shiftRelatedStandard = new ShiftRelatedStandard(flowPlan: standardFlowPlan,
                                                                           kbi: kbi,
                                                                           standardSet: standardSet)

      expect:
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) == envFlowPlan
   }

   def "should return the flowPlan from the shiftRelatedStandard if it is not null even if the KBI has flow plans defined and there is no EnvFlowPlan"() {

      def flowPlan = Mock(FlowPlan)

      def plannerModel = Mock(PlannerModel) {
         getPlannerMode() >> PlannerMode.STANDARD
         getEnvironmentData() >> environmentData
         getKBILaborConfigForKBI(kbi.getID()) >> Optional.of(kbiLaborConfig)
         getEnvFlowPlanForKBIAndEnvironment(kbi.getID(), 0) >> Optional.empty()
      }

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel

      def shiftRelatedStandard = new ShiftRelatedStandard(flowPlan: flowPlan,
                                                          kbi: kbi,
                                                          standardSet: standardSet)

      expect:
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) == flowPlan
   }

   def "should return the forecast flowPlan from the kbi if the shiftRelatedStandard does not have one defined and the plannerMode is not STANDARD and there is no EnvFlowPlan"() {

      def plannerModel = Mock(PlannerModel) {
         getPlannerMode() >> PlannerMode.PROJECTED
         getEnvironmentData() >> environmentData
         getKBILaborConfigForKBI(kbi.getID()) >> Optional.of(kbiLaborConfig)
         getEnvFlowPlanForKBIAndEnvironment(kbi.getID(), 0) >> Optional.empty()
      }

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel

      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi,
                                                          standardSet: standardSet)

      expect:
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) == forecastFlowPlan
   }

   def "should return the actflowPlan from the kbi if the shiftRelatedStandard does not have one defined and the plannerMode is STANDARD and there is no EnvFlowPlan"() {

      def plannerModel = Mock(PlannerModel) {
         getPlannerMode() >> PlannerMode.STANDARD
         getEnvironmentData() >> environmentData
         getKBILaborConfigForKBI(kbi.getID()) >> Optional.of(kbiLaborConfig)
         getEnvFlowPlanForKBIAndEnvironment(kbi.getID(), 0) >> Optional.empty()
      }

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel

      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi,
                                                          standardSet: standardSet)

      expect:
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) == actualFlowPlan
   }
}
