package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.DistributionMethod
import com.stano.planner.engine.entities.NonFlowedDistributionMethod
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BeginningWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EndingWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EvenWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.MiddleWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.VaryingWorkSpreader
import org.springframework.context.ApplicationContext
import spock.lang.Specification

public class DistributorFactoryTest extends Specification {

   def "test factory returns supported distribution methods"() {

      def applicationContext = Mock(ApplicationContext)
      def flowPlanDistributor = Mock(FlowPlanDistributor)
      def nonFlowedWorkDistributor = Mock(NonFlowedWorkDistributor)
      def openingWorkDistributor = Mock(OpeningWorkDistributor)
      def closingWorkDistributor = Mock(ClosingWorkDistributor)
      def beginningWorkSpreader = Mock(BeginningWorkSpreader)
      def endingWorkSpreader = Mock(EndingWorkSpreader)
      def shareWithDistributor = Mock(ShareWithDistributor)

      applicationContext.getBean("nonFlowedWorkDistributor", beginningWorkSpreader) >> nonFlowedWorkDistributor
      applicationContext.getBean("openingWorkDistributor") >> openingWorkDistributor
      applicationContext.getBean("closingWorkDistributor") >> closingWorkDistributor

      def distributorFactory = new DistributorFactory()
      distributorFactory.applicationContext = applicationContext
      distributorFactory.flowPlanDistributor = flowPlanDistributor
      distributorFactory.beginningWorkSpreader = beginningWorkSpreader
      distributorFactory.endingWorkSpreader = endingWorkSpreader
      distributorFactory.shareWithDistributor = shareWithDistributor

      def shiftRelatedStandard = new ShiftRelatedStandard(distributionMethod: distroMethod,
                                                          nonFlowedDistributionMethod: nonFlowedDistributionMethod)

      expect:
      output.isAssignableFrom(distributorFactory.getDistributor(shiftRelatedStandard).class)

      where:
      distroMethod                  | nonFlowedDistributionMethod           | output
      DistributionMethod.NON_FLOWED | NonFlowedDistributionMethod.BEGINNING | NonFlowedWorkDistributor
      DistributionMethod.FLOWED     | NonFlowedDistributionMethod.BEGINNING | FlowPlanDistributor
      DistributionMethod.OPENING    | null                                  | OpeningWorkDistributor
      DistributionMethod.CLOSING    | null                                  | ClosingWorkDistributor
      DistributionMethod.SHARE_WITH | null                                  | ShareWithDistributor
   }

   def "test unsupported distributions throw exceptions"() {
      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getDistributionMethod() >> distroMethod

      def distributorFactory = new DistributorFactory()

      when:
      distributorFactory.getDistributor(shiftRelatedStandard)

      then:
      thrown(expectedResult)

      where:
      distroMethod                 | expectedResult
      DistributionMethod.FILL_GAPS | UnsupportedOperationException
   }


   def "testing the spreader"() {

      def beginningWorkSpreader = Mock(BeginningWorkSpreader)
      def middleWorkSpreader = Mock(MiddleWorkSpreader)
      def endingWorkSpreader = Mock(EndingWorkSpreader)
      def evenWorkSpreader = Mock(EvenWorkSpreader)
      def varyingWorkSpreader = Mock(VaryingWorkSpreader)

      def distributorFactory = new DistributorFactory()
      distributorFactory.beginningWorkSpreader = beginningWorkSpreader
      distributorFactory.middleWorkSpreader = middleWorkSpreader
      distributorFactory.endingWorkSpreader = endingWorkSpreader
      distributorFactory.evenWorkSpreader = evenWorkSpreader
      distributorFactory.varyingWorkSpreader = varyingWorkSpreader

      expect:
      output.isAssignableFrom(distributorFactory.getNonFlowedWorkSpreader(nonFlowedDistributionMethod).class)

      where:
      nonFlowedDistributionMethod           | output
      NonFlowedDistributionMethod.BEGINNING | BeginningWorkSpreader
      NonFlowedDistributionMethod.MIDDLE    | MiddleWorkSpreader
      NonFlowedDistributionMethod.END       | EndingWorkSpreader
      NonFlowedDistributionMethod.EVEN      | EvenWorkSpreader
      NonFlowedDistributionMethod.VARYING   | VaryingWorkSpreader
   }
}
