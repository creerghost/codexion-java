package codexion.scheduler;

import codexion.config.SchedulerMode;
import java.util.Comparator;

public record DongleRequest(int coderId, long deadlineMs, long sequence) {
    // <> -> java generics - strictly enforced type hint
    // required for comparators (comparators - compares)
    // :: -> method reference
    // '''  java job -> job.createdAt() ''' 
    // '''  python lambda job: job.created_at  '''
    public static Comparator<DongleRequest> comparatorFor(SchedulerMode mode) {
        return switch(mode) {
            case null -> throw new IllegalArgumentException("mode must not be null");

            case FIFO -> Comparator.comparingLong(
            DongleRequest::sequence).
            thenComparingInt(DongleRequest::coderId
            );

            case EDF -> Comparator.comparingLong(
            DongleRequest::deadlineMs).
            thenComparingLong(DongleRequest::sequence).
            thenComparingInt(DongleRequest::coderId
            ); 
        };
    }
}
