package org.magnum.mobilecloud.video.auth;

import org.magnum.mobilecloud.video.client.VideoSvcApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.config.annotation.web.configuration.ResourceServerConfigurerAdapter;

/**
 *  This method is used to configure who is allowed to access which parts of our
 *  resource server (i.e. the "/video" endpoint)
 */
@Configuration
@EnableResourceServer
@Order(2)
public class ResourceServerConfig extends ResourceServerConfigurerAdapter {

  // This method configures the OAuth scopes required by clients to access
  // all of the paths in the video service.
  @Override
  public void configure(HttpSecurity http) throws Exception {
   /*
    http.csrf().disable();

    http
    .authorizeRequests()
      .antMatchers(VideoSvcApi.TOKEN_PATH).anonymous();

    // If you were going to reuse this class in another
    // application, this is one of the key sections that you
    // would want to change

    // Require all GET requests to have client "read" scope
    http
    .authorizeRequests()
      .antMatchers(HttpMethod.GET, "/**").access("#oauth2.hasScope('read')");

    // Require all other requests to have "write" scope
    http
    .authorizeRequests()
      .antMatchers(HttpMethod.POST,"/**").access("#oauth2.hasScope('write')");
    */


    http.authorizeRequests()
      .antMatchers(VideoSvcApi.TOKEN_PATH).anonymous()
      .antMatchers(HttpMethod.GET, "/video/**").access("#oauth2.hasScope('read')")
      .antMatchers(HttpMethod.POST,"/video/**").access("#oauth2.hasScope('write')")
      .and().csrf().disable();


  }

}

