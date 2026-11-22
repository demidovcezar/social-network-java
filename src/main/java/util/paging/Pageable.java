package util.paging;

/**
 * A request for one page: the page number (starting from 0) and the page size.
 */
public class Pageable {
    private int pageNumber;
    private int pageSize;

    /**
     * Creates a page request.
     *
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize the number of elements on a page
     */
    public Pageable(int pageNumber, int pageSize) {
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Returns the number of the page, starting from 0.
     *
     * @return the page number
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Returns the number of elements on a page.
     *
     * @return the page size
     */
    public int getPageSize() {
        return pageSize;
    }
}
