import java.io.Serializable;
import java.util.EventListener;

/**
 * Interface. Contains the handleStatusUpdate() method
 * @author Benjamin Kealey 101339153
 * @version November 16, 2026
 */
public interface UnoView extends EventListener, Serializable {
    /**
     * Handles status updates
     * @param event the UnoEvent to process
     */
    public void handleStatusUpdate(UnoEvent event);
}
