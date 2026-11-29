package cz.school.productmerge.controller;

import cz.school.productmerge.model.CorrectionRequest;
import cz.school.productmerge.model.ExportResult;
import cz.school.productmerge.model.LoadSummary;
import cz.school.productmerge.model.MergedProduct;
import cz.school.productmerge.model.ReportSummary;
import cz.school.productmerge.service.CatalogService;
import cz.school.productmerge.service.ExportService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CatalogController {

    private final CatalogService catalogService;
    private final ExportService exportService;

    public CatalogController(CatalogService catalogService, ExportService exportService) {
        this.catalogService = catalogService;
        this.exportService = exportService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<MergedProduct> products = catalogService.getAllProducts();
        long exportableCount = products.stream().filter(MergedProduct::isExportable).count();
        long excludedCount = products.size() - exportableCount;
        long conflictCount = products.stream().filter(p -> !p.getConflicts().isEmpty()).count();

        model.addAttribute("products", products);
        model.addAttribute("totalCount", products.size());
        model.addAttribute("exportableCount", exportableCount);
        model.addAttribute("excludedCount", excludedCount);
        model.addAttribute("conflictCount", conflictCount);
        model.addAttribute("lastLoadSummary", catalogService.getLastLoadSummary());
        model.addAttribute("lastExportResult", catalogService.getLastExportResult());
        return "index";
    }

    @GetMapping("/products/{id}/correct")
    public String showCorrectionForm(@PathVariable("id") String id, Model model) {
        MergedProduct product = catalogService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produkt nebyl nalezen: " + id));

        CorrectionRequest form = new CorrectionRequest();
        form.setName(product.getName());
        form.setDirectPrice(product.getPriceCzk());
        if (product.isPriceConflict()) {
            if (product.getPriceCzk() != null && product.getDispensaryPrice() != null
                    && product.getPriceCzk().compareTo(product.getDispensaryPrice()) == 0
                    && (product.getWarehousePrice() == null || product.getPriceCzk().compareTo(product.getWarehousePrice()) != 0)) {
                form.setPriceChoice("VYDEJNA");
            } else if (product.getPriceCzk() != null && product.getWarehousePrice() != null
                    && product.getPriceCzk().compareTo(product.getWarehousePrice()) == 0) {
                form.setPriceChoice("SKLAD");
            } else {
                form.setPriceChoice("CUSTOM");
                form.setCustomPrice(product.getPriceCzk());
            }
        } else {
            form.setPriceChoice("DIRECT");
        }
        form.setWarehouseStock(product.hasUnresolvedWarehouseDuplicate() ? null : product.getWarehouseStock());
        form.setDispensaryStock(product.hasUnresolvedDispensaryDuplicate() ? null : product.getDispensaryStock());
        form.setSelectedWarehouseIndex(product.getSelectedWarehouseIndex());
        form.setSelectedDispensaryIndex(product.getSelectedDispensaryIndex());

        model.addAttribute("product", product);
        model.addAttribute("correctionForm", form);
        return "correct";
    }

    @PostMapping("/products/{id}/correct")
    public String saveCorrection(@PathVariable("id") String id,
                                 @ModelAttribute("correctionForm") CorrectionRequest request,
                                 RedirectAttributes redirectAttributes) {
        try {
            MergedProduct updated = catalogService.applyCorrection(id, request);
            if (updated.isExportable()) {
                String totalText = updated.getTotalStock() != null ? updated.getTotalStock() + " ks" : "neznámá (null)";
                redirectAttributes.addFlashAttribute("successMessage",
                        "Oprava produktu " + updated.getId() + " byla uložena. Celková zásoba: "
                                + totalText + ". Záznam je připraven k exportu.");
            } else {
                redirectAttributes.addFlashAttribute("warningMessage",
                        "Změny produktu " + updated.getId() + " byly uloženy, ale záznam má stále nevyřešené chyby: "
                                + String.join("; ", updated.getExclusionReasons()));
            }
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/products/" + id + "/correct";
        }
    }

    @GetMapping("/report")
    public String report(Model model) {
        ReportSummary report = catalogService.buildReport();
        model.addAttribute("report", report);
        return "report";
    }

    @PostMapping("/export")
    public String exportCatalog(Model model) {
        ExportResult result = exportService.exportCatalog();
        model.addAttribute("exportResult", result);
        return "export-result";
    }

    @PostMapping("/reload")
    public String reloadInputs(RedirectAttributes redirectAttributes) {
        LoadSummary summary = catalogService.reload();
        redirectAttributes.addFlashAttribute("successMessage",
                "Vstupy znovu načteny: SKLAD = " + summary.warehouseFilesLoaded()
                        + " souborů, VÝDEJNA = " + summary.dispensaryFilesLoaded()
                        + " souborů, celkem produktů: " + summary.totalProducts() + ".");
        if (!summary.warnings().isEmpty()) {
            redirectAttributes.addFlashAttribute("warningMessage", String.join(" | ", summary.warnings()));
        }
        return "redirect:/";
    }
}
