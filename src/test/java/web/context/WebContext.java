package web.context;

/**
 * State yang dibagi antar step definition Web UI dalam satu skenario.
 * Di-inject PicoContainer sehingga otomatis bersih tiap skenario baru.
 */
public class WebContext {

    private String lastAlertMessage;
    private String selectedProductName;
    private String selectedProductPrice;

    public String getLastAlertMessage() {
        if (lastAlertMessage == null) {
            throw new IllegalStateException(
                    "Belum ada alert yang ditangkap pada skenario ini.");
        }
        return lastAlertMessage;
    }

    public void setLastAlertMessage(String lastAlertMessage) {
        this.lastAlertMessage = lastAlertMessage;
    }

    public String getSelectedProductName() {
        return selectedProductName;
    }

    public void setSelectedProductName(String selectedProductName) {
        this.selectedProductName = selectedProductName;
    }

    public String getSelectedProductPrice() {
        return selectedProductPrice;
    }

    public void setSelectedProductPrice(String selectedProductPrice) {
        this.selectedProductPrice = selectedProductPrice;
    }
}
