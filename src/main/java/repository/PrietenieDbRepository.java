package repository;

import domain.Pereche;
import domain.Prietenie;
import domain.Utilizator;
import util.paging.FriendsPagingRepository;
import util.paging.Page;
import util.paging.Pageable;
import validators.Validator;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database repository for friendships (PostgreSQL, table friendships), implemented with JDBC.
 * The id of a friendship is the pair (id1, id2), with id1 &lt; id2.
 */
public class PrietenieDbRepository implements Repository<Pereche<Integer, Integer>, Prietenie>, FriendsPagingRepository {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates the repository with the connection parameters.
     *
     * @param validator the validation strategy
     * @param url the database url
     * @param user the database user
     * @param password the database password
     */
    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a friendship by its pair of user ids.
     *
     * @param id the pair (id1, id2)
     * @return the friendship, or null if it does not exist
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Prietenie findOne(Pereche<Integer, Integer> id) {
        if(id==null)throw new IllegalArgumentException("Id-ul nu poate fi null");
        try(
                Connection c= DriverManager.getConnection(url,user,password);
                PreparedStatement ps=c.prepareStatement("SELECT * FROM  friendships WHERE  id1=? AND id2=?"))
        {
            ps.setInt(1,id.getE1());
            ps.setInt(2,id.getE2());
            try(ResultSet rs=ps.executeQuery())
            {
                if(rs.next())
                {
                    LocalDateTime data = rs.getTimestamp("friends_from").toLocalDateTime();
                    Prietenie nou=new Prietenie(rs.getInt("id1"),rs.getInt("id2"),data);
                    return nou;
                }
                return null;
            }

        }
        catch (SQLException e)
        {
            throw RepositoryException.din("Eroare la cautarea prieteniei", e);
        }

    }

    /**
     * Returns all friendships.
     *
     * @return all friendships from the database
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Iterable<Prietenie> findAll() {
        List<Prietenie> prietenii=new ArrayList<>();
        try(
                Connection c = DriverManager.getConnection(url,user,password);
                PreparedStatement ps=c.prepareStatement("SELECT * FROM friendships");
                ResultSet rs=ps.executeQuery())
        {
            while(rs.next())
            {
                LocalDateTime data = rs.getTimestamp("friends_from").toLocalDateTime();
                Prietenie nou=new Prietenie(rs.getInt("id1"),rs.getInt("id2"),data);
                prietenii.add(nou);

            }
        }
        catch(SQLException e)
        {
            throw RepositoryException.din("Nu s-au putut citi prieteniile", e);
        }
        return prietenii;
    }

    /**
     * Saves a friendship.
     *
     * @param entity the friendship to save
     * @return null if the friendship was saved, or the entity if it already exists
     * @throws IllegalArgumentException if entity is null
     * @throws validators.ValidationException if the friendship is not valid
     * @throws RepositoryException if the database cannot be accessed or a user does not exist
     */
    @Override
    public Prietenie save(Prietenie entity)
    {
        if(entity==null)throw new IllegalArgumentException("Prietenia nu poate fi null");
        validator.validate(entity);
        if (findOne(entity.getId()) != null) return entity;
        String sql = "INSERT INTO friendships(id1,id2,friends_from) VALUES(?,?,?)";
        try (
                Connection c=DriverManager.getConnection(url,user,password);
                PreparedStatement ps= c.prepareStatement(sql);
        )
        {
            ps.setInt(1,entity.getIdUtilizator1());
            ps.setInt(2,entity.getIdUtilizator2());
            LocalDateTime data =entity.getDate();
            ps.setTimestamp(3,Timestamp.valueOf(data));
            ps.executeUpdate();
        }
        catch(SQLException e)
        {
            throw RepositoryException.din("Eroare la salvarea prieteniei", e);
        }
        return null;
    }

    /**
     * Deletes a friendship.
     *
     * @param id the pair (id1, id2)
     * @return the deleted friendship, or null if it does not exist
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Prietenie delete(Pereche<Integer, Integer> id) {
        Prietenie gasit=findOne(id);
        if(gasit==null)return null;
        String sql="DELETE FROM friendships WHERE id1 = ? and id2=?";
        try(
                Connection c=DriverManager.getConnection(url,user,password);
                PreparedStatement ps= c.prepareStatement(sql);
        )
        {
            ps.setInt(1,id.getE1());
            ps.setInt(2,id.getE2());
            ps.executeUpdate();
            return  gasit;

        }
        catch (SQLException e)
        {
            throw RepositoryException.din("Eroare la stergerea prieteniei", e);
        }
    }

    /**
     * Updates the date of a friendship.
     *
     * @param entity the friendship with the new date
     * @return null if the friendship was updated, or the entity if it does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws validators.ValidationException if the friendship is not valid
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Prietenie update(Prietenie entity) {
        if(entity==null)
        {
            throw new IllegalArgumentException("Prietenia nu poate fi null");
        }
        validator.validate(entity);
        String sql="UPDATE friendships SET friends_from=? WHERE id1 =? and id2=?";
        try(
                Connection c=DriverManager.getConnection(url,user,password);
                PreparedStatement ps= c.prepareStatement(sql);
        )
        {
            ps.setTimestamp(1,Timestamp.valueOf(entity.getDate()));
            ps.setInt(2,entity.getIdUtilizator1());
            ps.setInt(3,entity.getIdUtilizator2());
            int randuri =ps.executeUpdate();
            if(randuri ==0)return entity;
            return null;
        }
        catch (SQLException e)
        {
            throw RepositoryException.din("Eroare la actualizarea prieteniei", e);
        }
    }
    /**
     * Returns one page of the friends of a user, ordered by id, with the total number of friends.
     * The count and the page are read on the same connection.
     *
     * @param userId the id of the user
     * @param pageable the page number (starting from 0) and the page size
     * @return the friends on the requested page and the total number of friends;
     *         the page is empty if the user has no friends or the page is after the last one
     * @throws RepositoryException if the database cannot be accessed
     */
    @Override
    public Page<Utilizator> findFriendsOnPage(Integer userId, Pageable pageable)
    {
        try (Connection c = DriverManager.getConnection(url, user, password))
        {
            int total = countFriends(c, userId);
            if (total > 0) {
                List<Utilizator> pePagina = friendsOnPage(c, userId, pageable);
                return new Page<>(pePagina, total);
            }
            return new Page<>(new ArrayList<>(), 0);
        }
        catch (SQLException e)
        {
            throw RepositoryException.din("Eroare la citirea prietenilor", e);
        }
    }

    /**
     * Counts the friends of a user, using an already opened connection.
     *
     * @param c the open connection (it is not closed here)
     * @param userId the id of the user
     * @return the number of friends
     * @throws SQLException if the query fails
     */
    private int countFriends(Connection c, Integer userId) throws SQLException
    {
        try (
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) AS count FROM friendships WHERE id1 = ? OR id2 = ?")
        )
        {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next()) {
                    return rs.getInt("count");
                }
                return 0;
            }
        }
    }

    /**
     * Reads the friends of a user for one page, with a single SELECT that joins users,
     * using an already opened connection. The friend is the other id of the friendship:
     * id2 if the user is id1, otherwise id1.
     *
     * @param c the open connection (it is not closed here)
     * @param userId the id of the user
     * @param pageable the page number (starting from 0) and the page size
     * @return the friends on the page, ordered by id
     * @throws SQLException if the query fails
     */
    private List<Utilizator> friendsOnPage(Connection c, Integer userId, Pageable pageable) throws SQLException
    {
        List<Utilizator> prieteni = new ArrayList<>();
        String sql = "SELECT u.* FROM friendships f "
                + "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END "
                + "WHERE f.id1 = ? OR f.id2 = ? "
                + "ORDER BY u.id LIMIT ? OFFSET ?";
        try (PreparedStatement ps = c.prepareStatement(sql))
        {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ps.setInt(4, pageable.getPageSize());
            ps.setInt(5, pageable.getPageSize() * pageable.getPageNumber());
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    prieteni.add(new Utilizator(rs.getInt("id"), rs.getString("last_name"), rs.getString("first_name")));
                }
            }
        }
        return prieteni;
    }
}
