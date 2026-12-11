package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.repository.UserRepository;
import edu.panpacific.supplies.service.PassService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.*;
@Controller
public class PassController {
  private final PassService svc; private final UserRepository users;
  public PassController(PassService s,UserRepository u){svc=s;users=u;}
  private long uid(Authentication a){ return users.findByUsername(a.getName()).orElseThrow().getId(); }
  private String base(HttpServletRequest r){ String p=r.getRequestURI(); return p.startsWith("/guard")?"/guard":p.startsWith("/officer")?"/officer":"/student"; }
  private String list(Model m,String title,String base,List<Map<String,Object>> rows,boolean filters,String q,String status){
    m.addAttribute("title",title); m.addAttribute("base",base); m.addAttribute("rows",rows); m.addAttribute("filters",filters); m.addAttribute("q",q); m.addAttribute("status",status); return "passes"; }
  private String fail(RedirectAttributes ra,String to,IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); return "redirect:"+to; }

  @GetMapping("/student/pass/new") String newForm(Model m){ m.addAttribute("title","Request Temporary Pass"); return "pass-new"; }
  @PostMapping("/student/pass/new")
  String create(@RequestParam String reason,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate neededDate,Authentication a,RedirectAttributes ra){
    try{ svc.create(uid(a),reason,neededDate); ra.addFlashAttribute("msg","Temporary pass request submitted."); return "redirect:/student/passes"; }
    catch(IllegalArgumentException e){ return fail(ra,"/student/pass/new",e); } }
  @GetMapping("/student/passes") String mine(Authentication a,Model m){ return list(m,"My Temporary Passes","/student",svc.list(uid(a),null,null),false,null,null); }

  @GetMapping("/officer/passes")
  String officerList(@RequestParam(required=false) String status,@RequestParam(required=false) String q,Model m){ return list(m,"Temporary Passes","/officer",svc.list(null,status,q),true,q,status); }
  @GetMapping("/guard/pending-passes") String pending(Model m){ return list(m,"Pending Passes","/guard",svc.list(null,"Pending",null),false,null,null); }
  @GetMapping("/guard/active-passes") String active(Model m){ return list(m,"Active Passes","/guard",svc.list(null,"Active",null),false,null,null); }
  @GetMapping("/guard/pass-history")
  String history(@RequestParam(required=false) String status,@RequestParam(required=false) String q,Model m){ return list(m,"Pass History","/guard",svc.list(null,status,q),true,q,status); }

  @GetMapping({"/student/passes/{id}","/guard/passes/{id}","/officer/passes/{id}"})
  String detail(@PathVariable long id,HttpServletRequest req,Authentication a,Model m){
    String b=base(req); var p=svc.get(id,b.equals("/student")?uid(a):null); if(p==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    m.addAttribute("p",p); m.addAttribute("base",b); m.addAttribute("title","Temporary Pass"); return "pass-detail"; }
  @PostMapping("/guard/passes/{id}/review")
  String review(@PathVariable long id,@RequestParam String action,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate validFrom,
                @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate validUntil,@RequestParam(required=false) String remarks,Authentication a,RedirectAttributes ra){
    try{ if("approve".equals(action)) svc.approve(id,uid(a),validFrom,validUntil,remarks); else svc.reject(id,uid(a),remarks); ra.addFlashAttribute("msg","approve".equals(action)?"Pass approved and pass number generated.":"Pass rejected."); }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/guard/passes/"+id; }
  @PostMapping("/guard/passes/{id}/revoke")
  String revoke(@PathVariable long id,@RequestParam String reason,Authentication a,RedirectAttributes ra){
    try{ svc.revoke(id,uid(a),reason); ra.addFlashAttribute("msg","Pass revoked."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/guard/passes/"+id; }
  @GetMapping({"/guard/verify","/officer/pass-verify"})
  String verify(@RequestParam(required=false) String no,HttpServletRequest req,Model m){
    String b=base(req); m.addAttribute("base",b); m.addAttribute("verifyUrl",b.equals("/guard")?"/guard/verify":"/officer/pass-verify"); m.addAttribute("no",no);
    if(no!=null&&!no.isBlank()){ m.addAttribute("searched",true); m.addAttribute("p",svc.byNo(no.trim().toUpperCase())); }
    m.addAttribute("title","Verify Pass"); return "pass-verify"; }
  @GetMapping("/guard/pass-reports")
  String reports(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model m){
    m.addAttribute("counts",svc.counts(from,to)); m.addAttribute("from",from); m.addAttribute("to",to); m.addAttribute("title","Pass Reports"); return "pass-reports"; }
}
