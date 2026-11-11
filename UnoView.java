public interface UnoView {
    public void handleStatusUpdate(Table table, int Card);
    public void handleStatusUpdate(Table table, Card card);
    /*
    TODO:
    which of these should we use? Do we just give an int that represents the position
    of the card we want to use, or do we pass the card itself?

    */
}
