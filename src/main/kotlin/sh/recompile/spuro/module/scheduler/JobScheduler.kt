package sh.recompile.spuro.module.scheduler

import org.koin.core.component.KoinComponent
import org.quartz.*
import org.quartz.CronScheduleBuilder.dailyAtHourAndMinute
import org.quartz.impl.StdSchedulerFactory


class JobScheduler() : KoinComponent {

//    private val factory: SchedulerFactory = StdSchedulerFactory()
//    val scheduler: Scheduler? = factory.scheduler
//
//    val schedule5second = SimpleScheduleBuilder
//        .simpleSchedule()
//        .withIntervalInSeconds(5)
//        .repeatForever()
//
//
//    init {
//        scheduler?.start()
//        stagingToSTTransfer()
//    }
//
//    fun stagingToSTTransfer() {
//        val job: JobDetail = JobBuilder.newJob(TestJob::class.java)
//            .withIdentity(TestJob.JOB_KEY)
//            .build()
//
//        val trigger = TriggerBuilder
//            .newTrigger()
//            .withIdentity(TestJob.TRIGGER_KEY)
//            .withSchedule(dailyAtHourAndMinute(15, 0))
////            .startNow()
////            .withSchedule(schedule5second)
//            .build()
//
//        scheduler?.scheduleJob(job, trigger)
//    }
//
//    fun stagingToSTTransferTest() {
//        scheduler?.triggerJob(TestJob.JOB_KEY) // simplest form
//    }
}
