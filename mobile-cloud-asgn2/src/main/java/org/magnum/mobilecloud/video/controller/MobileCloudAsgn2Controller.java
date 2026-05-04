package org.magnum.mobilecloud.video.controller;

import java.security.Principal;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.magnum.mobilecloud.video.client.VideoSvcApi;
import org.magnum.mobilecloud.video.repository.Video;
import org.magnum.mobilecloud.video.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;


@Controller
public class MobileCloudAsgn2Controller implements VideoSvcApi{

  @Autowired
  private VideoRepository videoRepository;

  @RequestMapping(value = VideoSvcApi.VIDEO_SVC_PATH, method=RequestMethod.GET)
  @ResponseBody
  public Collection<Video> getVideoLista(){
    //List<Video> videoList = Arrays.asList(new Video("abc","",1,2), new Video("def","",1,2));
    return (Collection<Video>) videoRepository.findAll();
  }


  @RequestMapping(value = VideoSvcApi.VIDEO_SVC_PATH+ "/{id}", method=RequestMethod.GET)
  @ResponseBody
  public Video getVideoByIds(@PathVariable("id") long id) {
    return videoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

  }

  @RequestMapping(value = VideoSvcApi.VIDEO_SVC_PATH, method=RequestMethod.POST)
  @ResponseBody
  public Video addVideoo(@RequestBody Video v) {
    return videoRepository.save(v);
  }

  @RequestMapping(value = VideoSvcApi.VIDEO_SVC_PATH +"/{id}/like", method=RequestMethod.POST)
  public ResponseEntity<Object> likeVideo(@PathVariable("id") long id, Principal p) {
    Video video = videoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    long likes = video.getLikes();
    Set<String> likedBy = video.getLikedBy();
    String user = p.getName();
    if(likes==0) {
      likes = likes+1;
      likedBy.add(user);
      video.setLikes(likes);
      video.setLikedBy(likedBy);
      videoRepository.save(video);
      return ResponseEntity.status(HttpStatus.OK).build();
    } else {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }



  }

  @RequestMapping(value = VideoSvcApi.VIDEO_SVC_PATH + "/{id}/unlike", method=RequestMethod.POST)
  public ResponseEntity<Object> unlikeVideo(@PathVariable("id") long id, Principal p) {

    Video video = videoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    long likes = video.getLikes();
    Set<String> likedBy = video.getLikedBy();
    String user = p.getName();
    if(likes==0 && likedBy.contains(user)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    } else {
      likes = likes-1;
      video.setLikes(likes);
      videoRepository.save(video);
      return ResponseEntity.status(HttpStatus.OK).build();

    }


  }


  @RequestMapping(value=VideoSvcApi.VIDEO_TITLE_SEARCH_PATH,method=RequestMethod.GET)
  @ResponseBody
  public Collection<Video> findByTitlee(@RequestParam(VideoSvcApi.TITLE_PARAMETER) String title){
    return videoRepository.findByName(title);
  }

  @RequestMapping(value=VideoSvcApi.VIDEO_DURATION_SEARCH_PATH,method=RequestMethod.GET)
  @ResponseBody
  public Collection<Video> findByDurationLessThann(@RequestParam(VideoSvcApi.DURATION_PARAMETER) long duration){
    return videoRepository.findByDurationLessThan(duration);
  }


  @Override
  public Collection<Video> getVideoList() {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Video getVideoById(long id) {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Video addVideo(Video v) {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Void likeVideo(long id) {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Void unlikeVideo(long id) {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Collection<Video> findByTitle(String title) {
    // TODO Auto-generated method stub
    return null;
  }


  @Override
  public Collection<Video> findByDurationLessThan(long duration) {
    // TODO Auto-generated method stub
    return null;
  }






}
