package edu.panpacific.supplies.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
/** Pass status shown to users is computed from dates: Approved passes become Active inside their validity window and Expired after it. */
@Service
public class PassService {
  private final JdbcTemplate db;
  public PassService(JdbcTemplate d){db=d;}
  private static boolean blank(String s){ return s==null||s.isBlank(); }
  private static final String SEL="SELECT p.id,p.student_id AS studentId,p.pass_no AS passNo,CASE WHEN p.status='Approved' AND CURDATE()>p.valid_until THEN 'Expired' WHEN p.status='Approved' AND CURDATE()>=p.valid_from THEN 'Active' ELSE p.status END AS status,p.reason,p.needed_date AS neededDate,p.valid_from AS validFrom,p.valid_until AS validUntil,p.review_remarks AS reviewRemarks,p.reviewed_at AS reviewedAt,p.revoke_reason AS revokeReason,p.created_at AS createdAt,u.full_name AS student,u.id_number AS idNumber,u.course_section AS course,g.full_name AS reviewer FROM temporary_passes p JOIN users u ON u.id=p.student_id LEFT JOIN users g ON g.id=p.reviewed_by";
  public void create(long uid,String reason,LocalDate needed){
    if(blank(reason)) throw new IllegalArgumentException("Please state why you cannot wear the required uniform.");
    if(needed==null||needed.isBefore(LocalDate.now())) throw new IllegalArgumentException("Choose today or a future date.");
    db.update("INSERT INTO temporary_passes(student_id,reason,needed_date) VALUES(?,?,?)",uid,reason.trim(),needed); }
  public List<Map<String,Object>> list(Long studentId,String status,String q){
    StringBuilder sb=new StringBuilder("SELECT * FROM ("+SEL+") t WHERE 1=1"); List<Object> a=new ArrayList<>();
    if(studentId!=null){ sb.append(" AND t.studentId=?"); a.add(studentId); }
    if(!blank(status)){ sb.append(" AND t.status=?"); a.add(status); }
    if(!blank(q)){ sb.append(" AND (t.passNo LIKE ? OR t.student LIKE ?)"); a.add("%"+q.trim()+"%"); a.add("%"+q.trim()+"%"); }
    return db.queryForList(sb.append(" ORDER BY t.id DESC").toString(),a.toArray()); }
  public Map<String,Object> get(long id,Long studentId){ var l=studentId==null?db.queryForList(SEL+" WHERE p.id=?",id):db.queryForList(SEL+" WHERE p.id=? AND p.student_id=?",id,studentId); return l.isEmpty()?null:l.get(0); }
  public Map<String,Object> byNo(String no){ var l=db.queryForList(SEL+" WHERE p.pass_no=?",no); return l.isEmpty()?null:l.get(0); }
  @Transactional
  public void approve(long id,long guardId,LocalDate from,LocalDate until,String remarks){
    if(from==null||until==null||until.isBefore(from)) throw new IllegalArgumentException("Set a valid start date and an expiration date that is not before it.");
    if(db.update("UPDATE temporary_passes SET status='Approved',pass_no=CONCAT('TP-',LPAD(id,6,'0')),valid_from=?,valid_until=?,review_remarks=?,reviewed_by=?,reviewed_at=NOW() WHERE id=? AND status='Pending'",from,until,remarks,guardId,id)==0) throw new IllegalArgumentException("This pass was already reviewed."); }
  @Transactional
  public void reject(long id,long guardId,String remarks){
    if(blank(remarks)) throw new IllegalArgumentException("Remarks are required when rejecting a pass.");
    if(db.update("UPDATE temporary_passes SET status='Rejected',review_remarks=?,reviewed_by=?,reviewed_at=NOW() WHERE id=? AND status='Pending'",remarks,guardId,id)==0) throw new IllegalArgumentException("This pass was already reviewed."); }
  @Transactional
  public void revoke(long id,long guardId,String reason){
    if(blank(reason)) throw new IllegalArgumentException("A reason is required to revoke a pass.");
    if(db.update("UPDATE temporary_passes SET status='Revoked',revoke_reason=?,reviewed_by=? WHERE id=? AND status='Approved' AND CURDATE()<=valid_until",reason,guardId,id)==0) throw new IllegalArgumentException("Only an approved, unexpired pass can be revoked."); }
  public List<Map<String,Object>> counts(LocalDate from,LocalDate to){
    return db.queryForList("SELECT t.status,COUNT(*) AS total FROM ("+SEL+") t WHERE DATE(t.createdAt) BETWEEN ? AND ? GROUP BY t.status ORDER BY t.status",from==null?LocalDate.of(2000,1,1):from,to==null?LocalDate.of(2999,12,31):to); }
  /** Passes a guard may see: approved or active only (never pending, rejected, revoked or expired ones). */
  public List<Map<String,Object>> listIssued(){
    return db.queryForList("SELECT * FROM ("+SEL+") t WHERE t.status IN ('Approved','Active') ORDER BY t.id DESC"); }
  public List<Object[]> summaryCards(){
    Map<String,Long> m=new HashMap<>(); counts(null,null).forEach(r->m.put((String)r.get("status"),((Number)r.get("total")).longValue()));
    return List.of(new Object[]{"c-amber",m.getOrDefault("Pending",0L),"Pending Passes"},new Object[]{"c-green",m.getOrDefault("Active",0L),"Active Passes"}); }
  public List<Object[]> cards(){
    Map<String,Long> m=new HashMap<>(); counts(null,null).forEach(r->m.put((String)r.get("status"),((Number)r.get("total")).longValue()));
    String[][] d={{"Pending","c-amber"},{"Active","c-green"},{"Approved","c-blue"},{"Expired","c-indigo"},{"Rejected","c-red"},{"Revoked","c-red"}};
    List<Object[]> c=new ArrayList<>(); for(String[] x:d) c.add(new Object[]{x[1],m.getOrDefault(x[0],0L),x[0]+" Passes"}); return c; }
}
