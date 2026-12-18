package states.timer;

public class RingingTimer extends ActiveTimer {
 	
	// use Singleton design pattern
	private RingingTimer() {}; // make constructor invisible to clients
    private static RingingTimer instance = null;
    public static RingingTimer Instance() {
        if(instance == null) instance = new RingingTimer();        
        return instance;
    }
    
    @Override
    protected void entry() {
        super.entry();
        ring = true;
    }

    @Override
    protected void exit() {
        super.exit();
        ring = false;
    }

    public String getDisplayString() {
        return "Time's up !";
    }
    
}
