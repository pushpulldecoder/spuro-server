package sh.recompile.spuro.module.scheduler

import org.koin.core.component.KoinComponent
import org.quartz.DisallowConcurrentExecution
import org.quartz.Job
import org.quartz.JobExecutionContext


@DisallowConcurrentExecution
class TestJob : Job, KoinComponent {


    override fun execute(context: JobExecutionContext) {
    }

    companion object {
    }
}

