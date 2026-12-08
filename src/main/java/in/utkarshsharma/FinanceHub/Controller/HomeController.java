package in.utkarshsharma.FinanceHub.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
//It allows your application to respond to different URLs with the exact same logic either access it with health or status
@RequestMapping({"/status", "/health"})
public class HomeController {

    @GetMapping()
    public String healthCheck(){
        return "Application is running";
    }
}
