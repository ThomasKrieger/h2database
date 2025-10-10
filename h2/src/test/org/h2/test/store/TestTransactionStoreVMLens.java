package org.h2.test.store;

import com.vmlens.api.AllInterleavings;
import com.vmlens.api.AllInterleavingsBuilder;
import org.h2.mvstore.MVMap;
import org.h2.mvstore.MVStore;
import org.h2.mvstore.tx.Transaction;
import org.h2.mvstore.tx.TransactionStore;
import org.h2.test.TestBase;

public class TestTransactionStoreVMLens extends TestBase {

    public static void main(String... a) throws Exception {
        TestBase.createCaller().init().testFromMain();
    }

    @Override
    public void test() throws Exception {
        testConcurrentPutAndGet();
    }

    private void testConcurrentPutAndGet() throws InterruptedException {
        try (AllInterleavings allInterleavings = new AllInterleavingsBuilder()
                .withMaximumAlternatingOrders(5)
                .withMaximumIterations(5)
                .build("testCacheLongKeyLIRSVMLens.testConcurrent")) {
            while (allInterleavings.hasNext()) {
                final MVStore s = new MVStore.Builder().open();
                TransactionStore ts = new TransactionStore(s);
                ts.init();
                Thread first = new Thread() {
                    @Override
                    public void run() {
                        Transaction transaction = ts.begin();
                        transaction.rollback();
                    }
                };
                first.start();
                Transaction transaction = ts.begin();
                transaction.commit();
                first.join();
                s.close();
            }

        }
    }

}
