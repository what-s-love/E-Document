package kz.edocument.repository;

import kz.edocument.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    @Transactional
    @Modifying
    @Query("update Session s set s.status = ?1 where s.id = ?2")
    int updateStatusById(String status, Long id);

    //ToDo По каким ещё параметрам выявлять повторный запрос данных по тому же коду? статус NEW?
    @Query("select (count(s) > 0) from Session s where s.code = ?1 and s.status = ?2")
    boolean existsByCodeAndStatus(Integer code, String status);
}
