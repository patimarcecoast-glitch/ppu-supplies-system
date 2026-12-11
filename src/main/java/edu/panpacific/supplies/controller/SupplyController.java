package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.service.RequestService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class SupplyController {
  private final RequestService svc;
  public SupplyController(RequestService s){svc=s;}
  @GetMapping({"/officer/supplies","/student/supplies"})
  String supplies(@RequestParam(required=false) String q,@RequestParam(required=false) Long edit,HttpServletRequest req,Model m){
    boolean officer=req.getRequestURI().startsWith("/officer");
    m.addAttribute("supplies",svc.supplies(q)); m.addAttribute("categories",svc.categories()); m.addAttribute("q",q);
    m.addAttribute("canEdit",officer); m.addAttribute("e",officer?svc.supply(edit):null); m.addAttribute("title",officer?"Supplies":"Available Supplies"); return "supplies"; }
  @PostMapping("/officer/supplies/save")
  String save(@RequestParam(required=false) Long id,@RequestParam String name,@RequestParam(required=false) String unit,@RequestParam Integer categoryId,
              @RequestParam Integer quantity,@RequestParam Integer minStock,@RequestParam(required=false) String description,RedirectAttributes ra){
    try{ svc.saveSupply(id,name,unit,categoryId,quantity,minStock,description); ra.addFlashAttribute("msg","Supply saved."); }
    catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/supplies"; }
  @PostMapping("/officer/supplies/{id}/delete")
  String delete(@PathVariable Long id,RedirectAttributes ra){
    try{ svc.deleteSupply(id); ra.addFlashAttribute("msg","Supply deleted."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/supplies"; }
  @GetMapping("/officer/categories")
  String categories(@RequestParam(required=false) Long edit,Model m){ m.addAttribute("categories",svc.categories()); m.addAttribute("e",svc.category(edit)); m.addAttribute("title","Categories"); return "categories"; }
  @PostMapping("/officer/categories/save")
  String saveCat(@RequestParam(required=false) Long id,@RequestParam String name,@RequestParam(required=false) String description,RedirectAttributes ra){
    try{ svc.saveCategory(id,name,description); ra.addFlashAttribute("msg","Category saved."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/categories"; }
  @PostMapping("/officer/categories/{id}/delete")
  String delCat(@PathVariable Long id,RedirectAttributes ra){
    try{ svc.deleteCategory(id); ra.addFlashAttribute("msg","Category deleted."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/categories"; }
}
