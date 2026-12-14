
package Admin;


public interface Reviewable {
    void approve();
    void reject();
    String getStatus();
}
