package com.stano.planner.engine.main.loader.kbi

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.repositories.KBIConfigEnvFlowPlanDAO
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.KBIConfig
import com.stano.planner.engine.entities.KBIConfigEnvFlowPlan
import com.stano.planner.engine.entities.KBISet
import com.stano.planner.engine.entities.StandardSet
import spock.lang.Specification

class KBIEnvFlowPlanLoaderTest extends Specification {

   def 'flow plans are mapped correctly to environment id then mapped to the kbi id'() {
      KBISet kbiSetOne = new KBISet(id: 1)

      KBI kbiOne = new KBI(id: 2)
      KBI kbiTwo = new KBI(id: 3)

      KBIConfig kbiConfigOne = new KBIConfig(id: 4, kbi: kbiOne, kbiSet: kbiSetOne)
      KBIConfig kbiConfigTwo = new KBIConfig(id: 5, kbi: kbiTwo, kbiSet: kbiSetOne)

      Environment environmentOne = new Environment(id: 6)
      Environment environmentTwo = new Environment(id: 7)

      FlowPlan flowPlanOne = new FlowPlan(id: 8)
      FlowPlan flowPlanTwo = new FlowPlan(id: 9)

      KBIConfigEnvFlowPlan kbiConfigEnvFlowPlanOne = new KBIConfigEnvFlowPlan(id: 10, kbiConfig: kbiConfigOne, environment: environmentOne, flowPlan: flowPlanOne)
      KBIConfigEnvFlowPlan kbiConfigEnvFlowPlanTwo = new KBIConfigEnvFlowPlan(id: 11, kbiConfig: kbiConfigTwo, environment: environmentTwo, flowPlan: flowPlanTwo)

      KBIConfigEnvFlowPlanDAO kbiConfigEnvFlowPlanDAO = Mock(KBIConfigEnvFlowPlanDAO) {
         findAllForKBISet(kbiSetOne.getID()) >> [kbiConfigEnvFlowPlanOne, kbiConfigEnvFlowPlanTwo]
      }
      KBIEnvFlowPlanLoader kbiEnvFlowPlanLoader = new KBIEnvFlowPlanLoader(kbiConfigEnvFlowPlanDAO)

      PlannerModel plannerModel = new PlannerModel(standardSet: new StandardSet(kbiSet: kbiSetOne));

      when:
      kbiEnvFlowPlanLoader.load(plannerModel)

      then:
      plannerModel.kbiToEnvFlowPlanMap == [ (kbiOne.getID()) : [(environmentOne.getID()) : flowPlanOne],
                                            (kbiTwo.getID()) : [(environmentTwo.getID()) : flowPlanTwo]]
   }
}
