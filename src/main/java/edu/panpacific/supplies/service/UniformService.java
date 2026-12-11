package edu.panpacific.supplies.service;
import org.springframework.dao.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class UniformService {
  private final JdbcTemplate db;
  public UniformService(JdbcTemplate d){db=d;}
  private static boolean blank(String s){ return s==null||s.isBlank(); }
  public List<Map<String,Object>> categories(){ return db.queryForList("SELECT id,name FROM uniform_categories ORDER BY name"); }
  public void saveCategory(String name){ if(blank(name)) throw new IllegalArgumentException("Category name is required.");
    try{ db.update("INSERT INTO uniform_categories(name) VALUES(?)",name.trim()); }catch(DuplicateKeyException e){ throw new IllegalArgumentException("That category already exists."); } }
  public List<Map<String,Object>> uniforms(){ return db.queryForList("SELECT u.id,u.name,u.description,c.name AS category,(SELECT COALESCE(SUM(s.quantity),0) FROM uniform_stock s WHERE s.uniform_id=u.id) AS total FROM uniforms u JOIN uniform_categories c ON c.id=u.category_id ORDER BY u.name"); }
  public void saveUniform(String name,Integer categoryId,String desc){ if(blank(name)||categoryId==null) throw new IllegalArgumentException("Uniform name and category are required.");
    try{ db.update("INSERT INTO uniforms(name,category_id,description) VALUES(?,?,?)",name.trim(),categoryId,desc); }catch(DuplicateKeyException e){ throw new IllegalArgumentException("That uniform already exists."); } }
  public List<Map<String,Object>> stock(){ return db.queryForList("SELECT s.id,u.name AS uniform,s.size,s.quantity FROM uniform_stock s JOIN uniforms u ON u.id=s.uniform_id ORDER BY u.name,s.size"); }
  public void addStock(Long uniformId,String size,Integer qty){
    if(uniformId==null||blank(size)||qty==null||qty<=0) throw new IllegalArgumentException("Uniform, size and a quantity above zero are required.");
    db.update("INSERT INTO uniform_stock(uniform_id,size,quantity) VALUES(?,?,?) ON DUPLICATE KEY UPDATE quantity=quantity+VALUES(quantity)",uniformId,size.trim().toUpperCase(),qty); }
  public List<Map<String,Object>> students(){ return db.queryForList("SELECT id,full_name AS name,id_number AS idNumber FROM users WHERE role='STUDENT' AND active=1 ORDER BY full_name"); }
  @Transactional
  public void issue(Long stockId,Long studentId,Integer qty,long officerId,String remarks){
    if(stockId==null||studentId==null||qty==null||qty<=0) throw new IllegalArgumentException("Choose a student, a uniform size and a quantity above zero.");
    var l=db.queryForList("SELECT uniform_id,size FROM uniform_stock WHERE id=?",stockId); if(l.isEmpty()) throw new IllegalArgumentException("Uniform stock not found.");
    if(db.update("UPDATE uniform_stock SET quantity=quantity-? WHERE id=? AND quantity>=?",qty,stockId,qty)==0) throw new IllegalArgumentException("Not enough uniform stock for that size.");
    db.update("INSERT INTO uniform_issuance(uniform_id,size,student_id,quantity,issued_by,remarks) VALUES(?,?,?,?,?,?)",l.get(0).get("uniform_id"),l.get(0).get("size"),studentId,qty,officerId,remarks); }
  public List<Map<String,Object>> issuances(){ return db.queryForList("SELECT i.id,u.name AS uniform,i.size,i.quantity,s.full_name AS student,o.full_name AS officer,i.issued_at AS issuedAt,i.remarks FROM uniform_issuance i JOIN uniforms u ON u.id=i.uniform_id JOIN users s ON s.id=i.student_id JOIN users o ON o.id=i.issued_by ORDER BY i.id DESC"); }
}
