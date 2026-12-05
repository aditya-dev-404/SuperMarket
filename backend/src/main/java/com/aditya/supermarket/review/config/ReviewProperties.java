package com.aditya.supermarket.review.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Review settings ({@code app.review.*}).
 *
 * @param topRatedMinCount products need at least this many reviews to be ranked by rating in the
 *     "Top rated" sort; products with fewer reviews are listed after them
 */
@Validated
@ConfigurationProperties(prefix = "app.review")
public record ReviewProperties(@DefaultValue("3") @Min(1) int topRatedMinCount) {}
