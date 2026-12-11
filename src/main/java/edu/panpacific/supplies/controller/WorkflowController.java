package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.repository.UserRepository;
import edu.panpacific.supplies.service.RequestService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
@Controller
public class WorkflowController {
  private final RequestService svc; private final UserRepository users;
  public WorkflowController(RequestService s,UserRepository u){svc=s;users=u;}
  private long uid(Authentication a){ return users.findByUsername(a.getName()).orElseThrow().getId(); }
  private String base(HttpServletRequest r){ String p=r.getRequestURI(); return p.startsWith("/officer")?"/officer":p.startsWith("/head")?"/head":"/student"; }
  private Map<Long,Integer> qtyMap(Map<String,String> all,String prefix){
    Map<Long,Integer> out=new LinkedHashMap<>();
    all.forEach((k,v)->{ if(k.startsWith(prefix)&&v!=null&&!v.isBlank()){ int q=Integer.parseInt(v.trim()); if(q>0||prefix.equals("rel_")) out.put(Long.parseLong(k.substring(prefix.length())),q); } });
    return out; }
  private String list(Model m,String title,String base,List<Map<String,Object>> rows,String action,boolean filters,String q,String status){
    m.addAttribute("title",title); m.addAttribute("base",base); m.addAttribute("rows",rows); m.addAttribute("action",action);
    m.addAttribute("filters",filters); m.addAttribute("q",q); m.addAttribute("status",status); return "requests"; }

  // ----- student / faculty / employee -----
  @GetMapping("/student/request/new") String newForm(Model m){ m.addAttribute("supplies",svc.supplies(null)); m.addAttribute("title","Submit Request"); return "request-new"; }
  @PostMapping("/student/request/new")
  String create(@RequestParam String purpose,@RequestParam Map<String,String> all,Authentication a,RedirectAttributes ra){
    try{ long id=svc.create(uid(a),purpose,qtyMap(all,"qty_")); ra.addFlashAttribute("msg","Request submitted."); return "redirect:/student/requests/"+id; }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); return "redirect:/student/request/new"; } }
  @GetMapping({"/student/requests","/student/history"}) String mine(Authentication a,Model m){ return list(m,"My Requests","/student",svc.requests(uid(a),null,null),null,false,null,null); }

  // ----- supplies officer -----
  @GetMapping("/officer/requests")
  String all(@RequestParam(required=false) String status,@RequestParam(required=false) String q,Model m){
    return list(m,"All Requests","/officer",svc.requests(null,status==null||status.isBlank()?null:List.of(status),q),null,true,q,status); }
  @GetMapping("/officer/releasing") String releasing(Model m){ return list(m,"Supply Releasing","/officer",svc.requests(null,List.of("Approved"),null),"release",false,null,null); }
  @PostMapping("/officer/requests/{id}/review")
  String review(@PathVariable long id,@RequestParam String action,@RequestParam(required=false) String remarks,Authentication a,RedirectAttributes ra){
    try{ svc.review(id,uid(a),"endorse".equals(action),remarks); ra.addFlashAttribute("msg","endorse".equals(action)?"Request endorsed to the Head of Administration.":"Request rejected."); }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/requests/"+id; }
  @GetMapping("/officer/release/{id}")
  String releaseForm(@PathVariable long id,Model m){
    var r=svc.request(id,null); if(r==null||!"Approved".equals(r.get("status"))) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    m.addAttribute("r",r); m.addAttribute("items",svc.items(id)); m.addAttribute("title","Release Form"); return "release-form"; }
  @PostMapping("/officer/release/{id}")
  String release(@PathVariable long id,@RequestParam String receivedBy,@RequestParam Map<String,String> all,Authentication a,RedirectAttributes ra){
    try{ svc.release(id,uid(a),receivedBy,qtyMap(all,"rel_")); ra.addFlashAttribute("msg","Supplies released and inventory updated."); return "redirect:/officer/receipt/"+id; }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); return "redirect:/officer/release/"+id; } }

  // ----- head of administration -----
  @GetMapping("/head/pending") String pending(Model m){ return list(m,"Pending Approval","/head",svc.requests(null,List.of("Endorsed"),null),null,false,null,null); }
  @GetMapping("/head/history") String history(Model m){ return list(m,"Approval History","/head",svc.headHistory(),null,false,null,null); }
  @PostMapping("/head/requests/{id}/decide")
  String decide(@PathVariable long id,@RequestParam String action,@RequestParam(required=false) String remarks,Authentication a,RedirectAttributes ra){
    try{ svc.decide(id,uid(a),"approve".equals(action),remarks); ra.addFlashAttribute("msg","approve".equals(action)?"Request approved.":"Request rejected."); }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/head/requests/"+id; }

  // ----- shared -----
  @GetMapping({"/student/requests/{id}","/officer/requests/{id}","/head/requests/{id}"})
  String detail(@PathVariable long id,HttpServletRequest req,Authentication a,Model m){
    String b=base(req); var r=svc.request(id,b.equals("/student")?uid(a):null);
    if(r==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    m.addAttribute("r",r); m.addAttribute("items",svc.items(id)); m.addAttribute("base",b); m.addAttribute("title","Request "+r.get("requestNo")); return "request-detail"; }
  @GetMapping({"/student/receipt/{id}","/officer/receipt/{id}"})
  String receipt(@PathVariable long id,HttpServletRequest req,Authentication a,Model m){
    String b=base(req); var rc=svc.receipt(id,b.equals("/student")?uid(a):null);
    if(rc==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    m.addAttribute("rc",rc); m.addAttribute("items",svc.items(id)); m.addAttribute("base",b); m.addAttribute("title","Receipt"); return "receipt"; }
}
