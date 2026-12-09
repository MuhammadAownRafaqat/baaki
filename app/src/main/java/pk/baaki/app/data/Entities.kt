package pk.baaki.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Normalised Pakistani number, for example +923001234567. */
    val phone: String,
    val note: String?,
    val createdAt: Long
)

@Entity(
    tableName = "dues",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class Due(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    /** Whole rupees. */
    val amount: Long,
    /** Start of the day, epoch millis. */
    val givenOn: Long,
    /** Start of the day, epoch millis, or null when no due date is set. */
    val dueOn: Long?
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    /** Whole rupees. */
    val amount: Long,
    /** Start of the day, epoch millis. */
    val paidOn: Long
)

/** One row of the customer list, with the balance already calculated by SQL. */
data class CustomerBalance(
    val id: Long,
    val name: String,
    val phone: String,
    val note: String?,
    val balance: Long,
    val hasOverdueDue: Boolean
) {
    val isOverdue: Boolean get() = hasOverdueDue && balance > 0
}
