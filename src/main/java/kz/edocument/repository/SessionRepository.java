package kz.edocument.repository;

import kz.edocument.dto.AdminQuerySessionDto;
import kz.edocument.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    @Transactional
    @Modifying
    @Query("update Session s set s.status = ?1 where s.id = ?2")
    int updateStatusById(String status, Long id);

    //ToDo По каким ещё параметрам выявлять повторный запрос данных по тому же коду? статус NEW?
    @Query("select (count(s) > 0) from Session s where s.code = ?1 and s.status = ?2")
    boolean existsByCodeAndStatus(Integer code, String status);

    @Query("""
             select new kz.edocument.dto.AdminQuerySessionDto(
                  s.id,
                  s.userId,
                  s.createdAt,
                  s.status,
                  pd.sessionIdVerigram,
                  pd.iin,
                  pd.docType,
                  o.name
             )
             from Session s
             join PersonalData pd on pd.session.id = s.id
             join Organization o on s.organization.id = o.id
             where s.status = 'SUCCESS' and pd.iin = ?1
             order by s.createdAt desc
            """)
    List<AdminQuerySessionDto> findByData_Iin(String iin);
}
