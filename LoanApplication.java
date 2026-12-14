
package Admin;

import java.math.BigDecimal;


public class LoanApplication extends Transaction implements Reviewable {
    private int loanId; 
    private String loanType;
    private String applicationDate;
    
    public LoanApplication(int loanId, String loanType, BigDecimal amount, String applicationDate){
     super(amount,"Pending");
     this.loanId = loanId; 
     this.loanType = loanType;
     this.applicationDate = applicationDate; 

}
        public int getLoanId() {
            return loanId;
        }
    public String getLoanType() {
        return loanType; 
    }
    public String getApplicationDate() { 
        return applicationDate;
    }

    @Override
    public void approve() {
        status = "Approved";
    }

    @Override
    public void reject() { 
        status = "Rejected";
    }

    @Override
    public String getDescription() {
        return loanType + " of " + amount + " filed on " + applicationDate + " (" + status + ")";
    }

}