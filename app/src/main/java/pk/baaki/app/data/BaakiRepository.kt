package pk.baaki.app.data

import kotlinx.coroutines.flow.Flow

class BaakiRepository(private val database: BaakiDatabase) {

    fun observeCustomerBalances(today: Long): Flow<List<CustomerBalance>> =
        database.customerDao().observeBalances(today)

    fun observeCustomer(customerId: Long): Flow<Customer?> =
        database.customerDao().observeCustomer(customerId)

    fun observeDues(customerId: Long): Flow<List<Due>> =
        database.dueDao().observeForCustomer(customerId)

    fun observePayments(customerId: Long): Flow<List<Payment>> =
        database.paymentDao().observeForCustomer(customerId)

    fun observePaymentsSince(since: Long): Flow<Long> =
        database.paymentDao().observeSumSince(since)

    suspend fun addCustomer(name: String, phone: String, note: String?): Long =
        database.customerDao().insert(
            Customer(name = name, phone = phone, note = note, createdAt = System.currentTimeMillis())
        )

    suspend fun addDue(customerId: Long, amount: Long, givenOn: Long, dueOn: Long?) {
        database.dueDao().insert(
            Due(customerId = customerId, amount = amount, givenOn = givenOn, dueOn = dueOn)
        )
    }

    suspend fun addPayment(customerId: Long, amount: Long, paidOn: Long) {
        database.paymentDao().insert(
            Payment(customerId = customerId, amount = amount, paidOn = paidOn)
        )
    }
}
