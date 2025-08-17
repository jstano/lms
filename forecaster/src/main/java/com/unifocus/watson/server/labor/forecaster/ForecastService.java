package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.rms.lms.lms_config.api_laborstandards.LaborStandardsQueryAPI;
import com.unifocus.rms.lms.lms_config.api_laborstandards.StandardSetDynamicRangeDTO;
import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.tbx.core.progress.ProxyProgress;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.hibernate.HibernateConnection;
import com.unifocus.watson.server.dao.StandardSetDAO;
import com.unifocus.watson.server.hibernate.entity.StandardSet;
import com.unifocus.watson.server.labor.engine.EngineMain;
import com.unifocus.watson.server.labor.forecaster.engine.ForecastMode;
import com.unifocus.watson.shared.WatsonServerSession;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Scope("prototype")
public class ForecastService {

   @Resource private SessionFactory watsonSessionFactory;
   @Resource private WatsonServerSession watsonSession;
   @Resource private ApplicationContext applicationContext;
   @Autowired
   private StandardSetDAO standardSetDAO;

   public void updateCalculatedKBIs(ForecastMode forecastMode,
                                    DateRange dateRange,
                                    int standardSetId,
                                    int propertyId,
                                    boolean isDynamicStandardSets,
                                    Progress progress) {

      int standardSetIdToUse = standardSetId;

      if (isDynamicStandardSets) {
         LaborStandardsQueryAPI laborStandardsQueryAPI = applicationContext.getBean(LaborStandardsQueryAPI.class);
         StandardSetDynamicRangeDTO highestRange = laborStandardsQueryAPI.getHighestStandardSetDynamicRange(propertyId);
         if (highestRange != null) {
            standardSetIdToUse = highestRange.getStandardSetId();
         }
      }

      StandardSet standardSet = standardSetDAO.findByID(standardSetIdToUse);
      if (standardSet == null) {
         return;
      }

      Connection connection = new HibernateConnection(watsonSessionFactory.getCurrentSession());

      try {
         Progress proxyProgress = new ProxyProgress(progress);

         proxyProgress.setMessage(ResourceMgr.lookup("res_startedCalculatingKBIs"));

         EngineMain.getInstance(watsonSession, connection, proxyProgress)
                   .updateCalculatedKBIs(connection,
                                         forecastMode,
                                         new TDate(dateRange.getStartDate()),
                                         new TDate(dateRange.getEndDate()),
                                         standardSet.getID());

         proxyProgress.setMessage(ResourceMgr.lookup("res_finishedCalculatingKBIs"));
      }
      finally {
         connection.close();
      }
   }
}
