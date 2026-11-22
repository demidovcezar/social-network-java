package util.paging;

import domain.Utilizator;

/**
 * A repository that can return the friends of a user page by page.
 */
public interface FriendsPagingRepository {
    /**
     * Returns one page of the friends of a user, ordered by id, and the total number of friends.
     *
     * @param userId the id of the user
     * @param pageable the page number (starting from 0) and the page size
     * @return the friends on the requested page and the total number of friends
     */
    Page<Utilizator> findFriendsOnPage(Integer userId, Pageable pageable);
}
