package util.paging;

import domain.Entity;
import repository.Repository;

/**
 * A repository that can return its entities page by page.
 *
 * @param <ID> the type of the identifier
 * @param <E> the type of the entity
 */
public interface PagingRepository<ID,E extends Entity<ID>> extends Repository<ID,E> {
    /**
     * Returns one page of entities, ordered by id, and the total number of entities.
     *
     * @param pageable the page number (starting from 0) and the page size
     * @return the entities on the requested page and the total number of entities
     */
    Page<E> findAllOnPage(Pageable pageable);

}
