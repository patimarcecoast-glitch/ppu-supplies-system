package edu.panpacific.supplies.service;
import org.springframework.dao.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.*;
import java.util.*;
@Service
public class RequestService {
  private final JdbcTemplate db;
  public RequestService(JdbcTemplate d){db=d;}
  private Map<String,Object> one(String sql,Object... a){ var l=db.queryForList(sql,a); return l.isEmpty()?null:l.get(0); }
  private static boolean blank(String s){ return s==null||s.isBlank(); }
  public long count(String sql,Object... a){ Long n=db.queryForObject(sql,Long.class,a); return n==null?0:n; }

  // ---- categories ----
  public List<Map<String,Object>> categories(){ return db.queryForList("SELECT c.id,c.name,c.description,(SELECT COUNT(*) FROM supplies s WHERE s.category_id=c.id) AS supplyCount FROM supply_categories c ORDER BY c.name"); }
  public Map<String,Object> category(Long id){ return id==null?null:one("SELECT id,name,description FROM supply_categories WHERE id=?",id); }
  public void saveCategory(Long id,String name,String desc){
    if(blank(name)) throw new IllegalArgumentException("Category name is required.");
    try{ if(id==null) db.update("INSERT INTO supply_categories(name,description) VALUES(?,?)",name.trim(),desc); else db.update("UPDATE supply_categories SET name=?,description=? WHERE id=?",name.trim(),desc,id); }
    catch(DuplicateKeyException e){ throw new IllegalArgumentException("That category already exists."); } }
  public void deleteCategory(Long id){ try{ db.update("DELETE FROM supply_categories WHERE id=?",id);}catch(DataIntegrityViolationException e){ throw new IllegalArgumentException("Cannot delete: this category still has supplies."); } }

  // ---- supplies ----
  public List<Map<String,Object>> supplies(String q){ String like="%"+(q==null?"":q.trim())+"%";
    return db.queryForList("SELECT s.id,s.name,s.unit,s.quantity,s.min_stock AS minStock,s.description,c.name AS category FROM supplies s JOIN supply_categories c ON c.id=s.category_id WHERE s.name LIKE ? OR c.name LIKE ? ORDER BY s.name",like,like); }
  public Map<String,Object> supply(Long id){ return id==null?null:one("SELECT id,name,unit,category_id AS categoryId,quantity,min_stock AS minStock,description FROM supplies WHERE id=?",id); }
  public void saveSupply(Long id,String name,String unit,Integer categoryId,Integer qty,Integer min,String desc){
    if(blank(name)||categoryId==null||qty==null||min==null) throw new IllegalArgumentException("Name, category, quantity and minimum stock are required.");
    if(qty<0||min<0) throw new IllegalArgumentException("Quantity and minimum stock cannot be negative.");
    String u=blank(unit)?"pc":unit.trim();
    try{ if(id==null) db.update("INSERT INTO supplies(name,unit,category_id,quantity,min_stock,description) VALUES(?,?,?,?,?,?)",name.trim(),u,categoryId,qty,min,desc);
      else db.update("UPDATE supplies SET name=?,unit=?,category_id=?,quantity=?,min_stock=?,description=? WHERE id=?",name.trim(),u,categoryId,qty,min,desc,id); }
    catch(DuplicateKeyException e){ throw new IllegalArgumentException("A supply with that name already exists."); } }
  public void deleteSupply(Long id){ try{ db.update("DELETE FROM supplies WHERE id=?",id);}catch(DataIntegrityViolationException e){ throw new IllegalArgumentException("Cannot delete: this supply is used in existing requests."); } }

  // ---- requests ----
  @Transactional
  public long create(long uid,String purpose,Map<Long,Integer> items){
    if(blank(purpose)) throw new IllegalArgumentException("Purpose of the request is required.");
    if(items.isEmpty()) throw new IllegalArgumentException("Select at least one supply and enter a quantity.");
    KeyHolder kh=new GeneratedKeyHolder();
    db.update(c->{ PreparedStatement p=c.prepareStatement("INSERT INTO supply_requests(requester_id,purpose) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS); p.setLong(1,uid); p.setString(2,purpose.trim()); return p; },kh);
    long id=kh.getKey().longValue();
    db.update("UPDATE supply_requests SET request_no=? WHERE id=?",String.format("REQ-%06d",id),id);
    for(var e:items.entrySet()) db.update("INSERT INTO supply_request_items(request_id,supply_id,qty_requested) VALUES(?,?,?)",id,e.getKey(),e.getValue());
    return id; }

  private static final String LIST="SELECT r.id,r.request_no AS requestNo,r.status,r.purpose,r.created_at AS createdAt,u.full_name AS requester,(SELECT COUNT(*) FROM supply_request_items i WHERE i.request_id=r.id) AS itemCount FROM supply_requests r JOIN users u ON u.id=r.requester_id WHERE 1=1";
  public List<Map<String,Object>> requests(Long requesterId,List<String> statuses,String q){
    StringBuilder sb=new StringBuilder(LIST); List<Object> a=new ArrayList<>();
    if(requesterId!=null){ sb.append(" AND r.requester_id=?"); a.add(requesterId); }
    if(statuses!=null&&!statuses.isEmpty()){ sb.append(" AND r.status IN (").append(String.join(",",Collections.nCopies(statuses.size(),"?"))).append(")"); a.addAll(statuses); }
    if(!blank(q)){ sb.append(" AND (r.request_no LIKE ? OR u.full_name LIKE ?)"); a.add("%"+q.trim()+"%"); a.add("%"+q.trim()+"%"); }
    return db.queryForList(sb.append(" ORDER BY r.id DESC").toString(),a.toArray()); }
  public List<Map<String,Object>> headHistory(){ return db.queryForList(LIST+" AND r.head_id IS NOT NULL ORDER BY r.id DESC"); }

  public Map<String,Object> request(long id,Long ownerId){
    String sql="SELECT r.id,r.request_no AS requestNo,r.status,r.purpose,r.created_at AS createdAt,u.full_name AS requester,u.email,o.full_name AS officerName,r.officer_remarks AS officerRemarks,r.officer_at AS officerAt,h.full_name AS headName,r.head_remarks AS headRemarks,r.head_at AS headAt,r.rejected_by AS rejectedBy FROM supply_requests r JOIN users u ON u.id=r.requester_id LEFT JOIN users o ON o.id=r.officer_id LEFT JOIN users h ON h.id=r.head_id WHERE r.id=?";
    return ownerId==null?one(sql,id):one(sql+" AND r.requester_id=?",id,ownerId); }
  public List<Map<String,Object>> items(long id){ return db.queryForList("SELECT i.id,s.name,s.unit,i.qty_requested AS requested,i.qty_released AS released,s.quantity AS stock FROM supply_request_items i JOIN supplies s ON s.id=i.supply_id WHERE i.request_id=? ORDER BY s.name",id); }

  @Transactional
  public void review(long id,long officerId,boolean endorse,String remarks){
    if(!endorse&&blank(remarks)) throw new IllegalArgumentException("Remarks are required when rejecting a request.");
    int n=db.update("UPDATE supply_requests SET status=?,officer_id=?,officer_remarks=?,officer_at=NOW(),rejected_by=? WHERE id=? AND status='Pending'",endorse?"Endorsed":"Rejected",officerId,remarks,endorse?null:"Supplies Officer",id);
    if(n==0) throw new IllegalArgumentException("This request was already reviewed."); }
  @Transactional
  public void decide(long id,long headId,boolean approve,String remarks){
    if(!approve&&blank(remarks)) throw new IllegalArgumentException("Remarks are required when rejecting a request.");
    int n=db.update("UPDATE supply_requests SET status=?,head_id=?,head_remarks=?,head_at=NOW(),rejected_by=? WHERE id=? AND status='Endorsed'",approve?"Approved":"Rejected",headId,remarks,approve?null:"Head of Administration",id);
    if(n==0) throw new IllegalArgumentException("This request is not awaiting approval."); }

  @Transactional
  public void release(long id,long officerId,String receivedBy,Map<Long,Integer> qty){
    if(blank(receivedBy)) throw new IllegalArgumentException("Enter the full name of the person receiving the supplies.");
    var req=one("SELECT status FROM supply_requests WHERE id=? FOR UPDATE",id);
    if(req==null||!"Approved".equals(req.get("status"))) throw new IllegalArgumentException("Only approved requests can be released.");
    int total=0;
    for(var it:db.queryForList("SELECT id,supply_id,qty_requested FROM supply_request_items WHERE request_id=?",id)){
      long itemId=((Number)it.get("id")).longValue(); int asked=((Number)it.get("qty_requested")).intValue(); int q=qty.getOrDefault(itemId,0);
      if(q<0||q>asked) throw new IllegalArgumentException("Released quantity cannot exceed the requested quantity.");
      if(q>0&&db.update("UPDATE supplies SET quantity=quantity-? WHERE id=? AND quantity>=?",q,it.get("supply_id"),q)==0) throw new IllegalArgumentException("Not enough stock to release the quantity entered.");
      db.update("UPDATE supply_request_items SET qty_released=? WHERE id=?",q,itemId); total+=q; }
    if(total==0) throw new IllegalArgumentException("Release at least one item.");
    KeyHolder kh=new GeneratedKeyHolder();
    db.update(c->{ PreparedStatement p=c.prepareStatement("INSERT INTO supply_releases(request_id,released_by,received_by) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS); p.setLong(1,id); p.setLong(2,officerId); p.setString(3,receivedBy.trim()); return p; },kh);
    long rid=kh.getKey().longValue();
    db.update("UPDATE supply_releases SET receipt_no=? WHERE id=?",String.format("REC-%06d",rid),rid);
    db.update("UPDATE supply_requests SET status='Released' WHERE id=?",id); }

  public Map<String,Object> receipt(long requestId,Long ownerId){
    String sql="SELECT rel.receipt_no AS receiptNo,rel.received_by AS receivedBy,rel.released_at AS releasedAt,ru.full_name AS releasedBy,r.id AS requestId,r.request_no AS requestNo,q.full_name AS requester FROM supply_releases rel JOIN supply_requests r ON r.id=rel.request_id JOIN users q ON q.id=r.requester_id JOIN users ru ON ru.id=rel.released_by WHERE r.id=?";
    return ownerId==null?one(sql,requestId):one(sql+" AND r.requester_id=?",requestId,ownerId); }

  // ---- dashboards ----
  public List<Object[]> cards(String kind,Long uid){
    List<Object[]> c=new ArrayList<>();
    switch(kind){
      case "officer" -> { c.add(new Object[]{"c-blue",count("SELECT COUNT(*) FROM supplies"),"Total Supplies"});
        c.add(new Object[]{"c-red",count("SELECT COUNT(*) FROM supplies WHERE quantity<=min_stock"),"Low Stock Items"});
        c.add(new Object[]{"c-amber",count("SELECT COUNT(*) FROM supply_requests WHERE status='Pending'"),"Pending Requests"});
        c.add(new Object[]{"c-indigo",count("SELECT COUNT(*) FROM supply_requests WHERE status='Endorsed'"),"Endorsed (with Head)"});
        c.add(new Object[]{"c-green",count("SELECT COUNT(*) FROM supply_requests WHERE status='Approved'"),"Approved – Ready to Release"});
        c.add(new Object[]{"c-teal",count("SELECT COUNT(*) FROM supply_requests WHERE status='Released'"),"Released"}); }
      case "head" -> { c.add(new Object[]{"c-amber",count("SELECT COUNT(*) FROM supply_requests WHERE status='Endorsed'"),"Awaiting My Approval"});
        c.add(new Object[]{"c-green",count("SELECT COUNT(*) FROM supply_requests WHERE head_id IS NOT NULL AND status IN ('Approved','Released')"),"Approved"});
        c.add(new Object[]{"c-red",count("SELECT COUNT(*) FROM supply_requests WHERE head_id IS NOT NULL AND status='Rejected'"),"Rejected"}); }
      default -> { for(String s:new String[]{"Pending","Endorsed","Approved","Rejected","Released"})
          c.add(new Object[]{"Rejected".equals(s)?"c-red":"Approved".equals(s)?"c-green":"c-amber",count("SELECT COUNT(*) FROM supply_requests WHERE requester_id=? AND status=?",uid,s),s+" Requests"});
        c.add(new Object[]{"c-blue",count("SELECT COUNT(*) FROM supplies"),"Total Supplies"}); }
    }
    return c; }
}
