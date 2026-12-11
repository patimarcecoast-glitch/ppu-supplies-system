package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.repository.UserRepository;
import edu.panpacific.supplies.service.UniformService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class UniformController {
  private final UniformService svc; private final UserRepository users;
  public UniformController(UniformService s,UserRepository u){svc=s;users=u;}
  @GetMapping("/officer/uniforms")
  String page(Model m){ m.addAttribute("uniforms",svc.uniforms()); m.addAttribute("categories",svc.categories()); m.addAttribute("stock",svc.stock()); m.addAttribute("title","Uniforms"); return "uniforms"; }
  @PostMapping("/officer/uniforms/category") String cat(@RequestParam String name,RedirectAttributes ra){ try{ svc.saveCategory(name); ra.addFlashAttribute("msg","Category added."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); } return "redirect:/officer/uniforms"; }
  @PostMapping("/officer/uniforms/save") String save(@RequestParam String name,@RequestParam Integer categoryId,@RequestParam(required=false) String description,RedirectAttributes ra){ try{ svc.saveUniform(name,categoryId,description); ra.addFlashAttribute("msg","Uniform added."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); } return "redirect:/officer/uniforms"; }
  @PostMapping("/officer/uniforms/stock") String stock(@RequestParam Long uniformId,@RequestParam String size,@RequestParam Integer quantity,RedirectAttributes ra){ try{ svc.addStock(uniformId,size,quantity); ra.addFlashAttribute("msg","Stock updated."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); } return "redirect:/officer/uniforms"; }
  @GetMapping("/officer/uniform-issuance")
  String issuance(Model m){ m.addAttribute("students",svc.students()); m.addAttribute("stock",svc.stock()); m.addAttribute("issuances",svc.issuances()); m.addAttribute("title","Uniform Issuance"); return "uniform-issuance"; }
  @PostMapping("/officer/uniform-issuance")
  String issue(@RequestParam Long stockId,@RequestParam Long studentId,@RequestParam Integer quantity,@RequestParam(required=false) String remarks,Authentication a,RedirectAttributes ra){
    try{ svc.issue(stockId,studentId,quantity,users.findByUsername(a.getName()).orElseThrow().getId(),remarks); ra.addFlashAttribute("msg","Uniform issued and stock updated."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("err",e.getMessage()); }
    return "redirect:/officer/uniform-issuance"; }
}
