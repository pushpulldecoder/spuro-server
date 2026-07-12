package sh.recompile.spuro.module.scheduler

import org.quartz.DisallowConcurrentExecution
import org.quartz.Job
import org.quartz.JobExecutionContext


@DisallowConcurrentExecution
class TestJob : Job {


    override fun execute(context: JobExecutionContext) {
    }

    companion object {
    }
}

