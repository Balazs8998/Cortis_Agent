package dev.rehm.lingua.tool.execution;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class ToolExecutionBatch{
     private final long[] deadlinesNanos;
     private final AtomicReferenceArray<Instant> toolStartedAt;
     private final AtomicLongArray finishedAtNanos;
     private final AtomicReferenceArray<Thread>toolThreads;
     private final List<Future<ToolExecutionResult>> futures;

    public ToolExecutionBatch(
            int approved
    ) {
        this.deadlinesNanos = new long[approved];
        this.toolStartedAt = new AtomicReferenceArray<>(approved);
        this.finishedAtNanos = new AtomicLongArray(approved);
        this.toolThreads = new AtomicReferenceArray<>(approved);
        this.futures = new ArrayList<>();
    }

     public long getDeadlineNanos(int index) {
         return this.deadlinesNanos[index];
     }

     public void setDeadlinesNanos(int index, long deadLine){
        deadlinesNanos[index] = deadLine;
     }

     public Instant getToolStatedAt(int index){
         return this.toolStartedAt.get(index);
     }

     public void setToolStartedAt(int index, Instant startedAt){
         this.toolStartedAt.set(index, startedAt);
     }

    public long getFinishedAtNanos(int index) {
        return finishedAtNanos.get(index);
    }

    public void setFinishedAtNanos(int index, long finishedAtNanos){
        this.finishedAtNanos.set(index,finishedAtNanos);
    }


    public Thread getToolThreads(int index) {
        return toolThreads.get(index);
    }

    public void setToolThread(int index, Thread thread){
        this.toolThreads.set(index, thread);
    }

    public void addFuture(Future<ToolExecutionResult> futures) {
        this.futures.add(futures);
    }

    public Future<ToolExecutionResult> getFuture(int index) {
        return this.futures.get(index);
    }

    public  List<Future<ToolExecutionResult>> getFutures() {
        return List.copyOf(this.futures);
    }

    public boolean isDeadlineExceeded(int index) {
        long finishedAt = getFinishedAtNanos(index);

        long referenceTime = finishedAt == 0
                ? System.nanoTime()
                : finishedAt;

        return referenceTime - getDeadlineNanos(index) > 0;
    }

}
