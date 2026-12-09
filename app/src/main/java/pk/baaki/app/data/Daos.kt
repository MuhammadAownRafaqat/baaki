package pk.baaki.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {

    @Query(
        """
        SELECT c.id AS id,
               c.name AS name,
               c.phone AS phone,
               c.note AS note,
               COALESCE(d.total, 0) - COALESCE(p.total, 0) AS balance,
               CASE WHEN EXISTS (
                   SELECT 1 FROM dues od
                   WHERE od.customerId = c.id AND od.dueOn IS NOT NULL AND od.dueOn < :today
               ) THEN 1 ELSE 0 END AS hasOverdueDue
        FROM customers c
        LEFT JOIN (SELECT customerId, SUM(amount) AS total FROM dues GROUP BY customerId) d
            ON d.customerId = c.id
        LEFT JOIN (SELECT customerId, SUM(amount) AS total FROM payments GROUP BY customerId) p
            ON p.customerId = c.id
        ORDER BY balance DESC, c.name COLLATE NOCASE ASC
        """
    )
    fun observeBalances(today: Long): Flow<List<CustomerBalance>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun observeCustomer(customerId: Long): Flow<Customer?>

    @Insert
    suspend fun insert(customer: Customer): Long
}

@Dao
interface DueDao {

    @Query("SELECT * FROM dues WHERE customerId = :customerId ORDER BY givenOn DESC, id DESC")
    fun observeForCustomer(customerId: Long): Flow<List<Due>>

    @Insert
    suspend fun insert(due: Due): Long
}

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payments WHERE customerId = :customerId ORDER BY paidOn DESC, id DESC")
    fun observeForCustomer(customerId: Long): Flow<List<Payment>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE paidOn >= :since")
    fun observeSumSince(since: Long): Flow<Long>

    @Insert
    suspend fun insert(payment: Payment): Long
}
