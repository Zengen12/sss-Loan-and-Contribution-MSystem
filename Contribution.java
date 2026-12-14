
package Admin;

import java.math.BigDecimal;


public class Contribution extends Transaction {
    private int contributionId;
    private String month;
    
    public Contribution(int contributionId, String month, BigDecimal amount, String status){
        super(amount,status); 
        this.contributionId = contributionId; 
        this.month = month;
}
    public int getContributionId(){
        return contributionId;
    }
    public String getMonth(){
        return month;
    }
    public void setMonth(String month){
        this.month = month;
    }
         @Override
    public String getDescription() {
        return "Contribution for " + month + ": " + amount + " (" + status + ")";
    }
}
