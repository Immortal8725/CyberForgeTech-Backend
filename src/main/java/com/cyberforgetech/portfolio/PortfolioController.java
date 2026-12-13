package com.cyberforgetech.portfolio;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cyberforgetech.identity.AuthCookies;

@RestController
@RequestMapping("/api/portfolio")
class PortfolioController {
  private final PortfolioService portfolio;

  PortfolioController(PortfolioService portfolio) {
    this.portfolio = portfolio;
  }

  @GetMapping
  Map<String, Object> list() {
    return portfolio.published();
  }

  @GetMapping("/manage")
  List<Map<String, Object>> manage(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token) {
    return portfolio.manage(token);
  }

  @PutMapping("/{slug}")
  Map<String, Object> save(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token,
      @PathVariable String slug,
      @RequestBody Map<String, Object> body) {
    return portfolio.save(token, slug, body);
  }

  @DeleteMapping("/{slug}")
  void delete(
      @CookieValue(name = AuthCookies.SESSION, required = false) String token,
      @PathVariable String slug) {
    portfolio.delete(token, slug);
  }
}
