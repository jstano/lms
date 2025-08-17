package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.NonFlowedDistributionMethod;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BeginningWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EndingWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EvenWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.MiddleWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.VaryingWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.WorkSpreader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class DistributorFactory {

   @Autowired private ApplicationContext applicationContext;
   @Autowired private FlowPlanDistributor flowPlanDistributor;
   @Autowired private ShareWithDistributor shareWithDistributor;

   @Autowired private BeginningWorkSpreader beginningWorkSpreader;
   @Autowired private MiddleWorkSpreader middleWorkSpreader;
   @Autowired private EndingWorkSpreader endingWorkSpreader;
   @Autowired private EvenWorkSpreader evenWorkSpreader;
   @Autowired private VaryingWorkSpreader varyingWorkSpreader;
   @Autowired private OpeningWorkDistributor  openingWorkDistributor;
   @Autowired private ClosingWorkDistributor closingWorkDistributor;

   public Distributor getDistributor(ShiftRelatedStandard shiftRelatedStandard) {

      switch (shiftRelatedStandard.getDistributionMethod()) {
         case NON_FLOWED:
            return getNonFlowedDistributor(shiftRelatedStandard.getNonFlowedDistributionMethod());
         case FLOWED:
            return flowPlanDistributor;
         case OPENING:
            return openingWorkDistributor;
         case CLOSING:
            return closingWorkDistributor;
         case FILL_GAPS:
            throw new UnsupportedOperationException("Not Implemented yet");
         case SHARE_WITH:
            return shareWithDistributor;
         default:
            throw new UnsupportedOperationException("You should not get here");
      }
   }

   public WorkSpreader getNonFlowedWorkSpreader(NonFlowedDistributionMethod nonFlowedDistributionMethod) {

      switch (nonFlowedDistributionMethod) {
         case BEGINNING:
            return beginningWorkSpreader;
         case MIDDLE:
            return middleWorkSpreader;
         case END:
            return endingWorkSpreader;
         case EVEN:
            return evenWorkSpreader;
         case VARYING:
            return varyingWorkSpreader;
         default:
            throw new UnsupportedOperationException("You should not get here");
      }
   }


   public Distributor getNonFlowedDistributor(NonFlowedDistributionMethod nonFlowedDistributionMethod) {
      return applicationContext.getBean(NonFlowedWorkDistributor.class,
                                        getNonFlowedWorkSpreader(nonFlowedDistributionMethod));
   }
}
