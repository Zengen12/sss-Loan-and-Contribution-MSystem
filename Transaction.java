
package Admin;

import java.math.BigDecimal;

public abstract class Transaction {
    protected BigDecimal amount;
    protected String status;

    public Transaction(BigDecimal amount, String status) {
        this.amount = amount;
        this.status = status;
    }

    public BigDecimal getAmount() { 
        return amount; 
    }
    public String getStatus() { 
        return status; 
    }
    public void setAmount(BigDecimal amount) { 
        this.amount = amount; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }

    public abstract String getDescription();
}