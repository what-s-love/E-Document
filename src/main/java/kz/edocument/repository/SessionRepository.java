package kz.edocument.repository;

import kz.edocument.dto.AdminResponseSessionDto;
import kz.edocument.model.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
            select new kz.edocument.dto.AdminResponseSessionDto(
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
    List<AdminResponseSessionDto> findByData_Iin(String iin);

    @Query("""
            select new kz.edocument.dto.AdminResponseSessionDto(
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
            where 
                (:iin is null or pd.iin = :iin) and
                (:userId is null or s.userId = :userId) and
                (:startDate is null or s.createdAt >= CAST(:startDate AS timestamp)) and
                (:endDate is null or s.createdAt <= CAST(:endDate AS timestamp))
            order by s.createdAt desc
            """)
    Page<AdminResponseSessionDto> findSessions(
            @Param("iin") String iin,
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
