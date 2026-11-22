package util.paging;
/**
 * One page of results: the elements on the page and the total number of elements.
 *
 * @param <E> the type of the elements
 */
public class Page<E> {

    private Iterable<E> elementsOnPage;
    private int totalNumberOfElements;

    /**
     * Creates a page.
     *
     * @param elementsOnPage the elements on this page
     * @param totalNumberOfElements the total number of elements, over all pages
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Returns the elements on this page.
     *
     * @return the elements on this page
     */
    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * Returns the total number of elements, over all pages.
     *
     * @return the total number of elements
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
