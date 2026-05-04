package org.magnum.dataup;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.servlet.MultipartConfigElement;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.IOUtils;
import org.apache.http.client.utils.URIBuilder;
import org.magnum.dataup.model.Video;
import org.magnum.dataup.model.VideoStatus;
import org.magnum.dataup.model.VideoStatus.VideoState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import retrofit.client.Header;
import retrofit.client.Response;
import retrofit.http.Multipart;
import retrofit.http.Streaming;
import retrofit.mime.TypedFile;
import retrofit.mime.TypedInput;

@Controller
public class MobileCloudAsgn1Controller implements VideoSvcApi{

  private static final HttpStatus NOT_FOUND = HttpStatus.NOT_FOUND;

  private List<Video> videos = new CopyOnWriteArrayList<Video>();

  private VideoFileManager videoDataMgr;

  private Logger log = LoggerFactory.getLogger(MobileCloudAsgn1Controller.class);


  @RequestMapping(value=VideoSvcApi.VIDEO_SVC_PATH, method = RequestMethod.GET)
  @ResponseBody
  public Collection<Video> getVideoListt() {
    // TODO Auto-generated method stub
    return videos;
  }


  @RequestMapping(value =VideoSvcApi.VIDEO_SVC_PATH, method = RequestMethod.POST)
  @ResponseBody
  public Video addVideoo(@RequestBody Video v) {
    // TODO Auto-generated method stub
    if(v.getId()==0) {
      v.setId(videos.size()+1);
    }
    v.setDataUrl(getDataUrl(v.getId()));
    videos.add(v);
    return videos.get(videos.size()-1);
  }

  //@PostMapping(VideoSvcApi.VIDEO_DATA_PATH)
  @RequestMapping(value=VideoSvcApi.VIDEO_DATA_PATH,method = RequestMethod.POST)
  @ResponseBody
  public VideoStatus setVideoDataa(@PathVariable(VideoSvcApi.ID_PARAMETER)long id, @RequestPart(VideoSvcApi.DATA_PARAMETER)MultipartFile videoData) {
    // TODO Auto-generated method stub

    Optional<Video> optVideo = videos.stream().filter(v->v.getId()==id).findFirst();
    Video video;
    InputStream in;

    try {
      video = optVideo.get();
      video.setDataUrl(getDataUrl(id));
      log.info("video.getContentType() = "+video.getContentType());
      log.info("videoData.getContentType() = "+videoData.getContentType());
    }catch(NoSuchElementException e) {
      throw new ResponseStatusException(NOT_FOUND, "non-existant video");
    }

    try {
       in = videoData.getInputStream();
    } catch (IOException e) {
      // TODO Auto-generated catch block
      //e.printStackTrace();
      throw new ResponseStatusException(NOT_FOUND, "non-existant video data");
    }

    try {

      if(videoData.getContentType().equals("video/mp4")) {
        videoDataMgr = VideoFileManager.get();
        videoDataMgr.saveVideoData(video, in);
        log.info("Video saved dataurl = "+video.getDataUrl());
      }

    } catch (IOException ex) {
      // TODO Auto-generated catch block
         ex.printStackTrace();
    }


    return new VideoStatus(VideoState.READY);
  }


  @RequestMapping(value=VideoSvcApi.VIDEO_DATA_PATH, method=RequestMethod.GET)
  @ResponseBody
  public ResponseEntity<byte[]> getDataa(@PathVariable(VideoSvcApi.ID_PARAMETER)long id) {
    // TODO Auto-generated method stub
    Optional<Video> optVideo = videos.stream().filter(v->v.getId()==id).findFirst();
    String mimeType;
    File file ;
    ByteArrayOutputStream byteArrayOutputStream ;
    byte[] byteArray = null ;
    List<Header> headers = new ArrayList<>();
    String url = getDataUrl(id);

      try {
          Video video = optVideo.get();
          mimeType = video.getContentType();
          try {
            file = new File("src/test/resources/temp.mp4");
            if(!file.exists()) {
              file.createNewFile();
            }else {
              file.deleteOnExit();
              file.createNewFile();
            }
            byteArrayOutputStream = new ByteArrayOutputStream();
            videoDataMgr = VideoFileManager.get();
            videoDataMgr.copyVideoData(video, byteArrayOutputStream);
            byteArray = byteArrayOutputStream.toByteArray();
            try(OutputStream outputStream = new FileOutputStream("src/test/resources/temp.mp4")) {
              byteArrayOutputStream.writeTo(outputStream);

          }
            byteArrayOutputStream.flush();
            byteArrayOutputStream.close();
            //log.info("video.getDataContentType() = "+video.getContentType());
          }
            catch(IOException e) {
            //e.printStackTrace();
            //throw new ResponseStatusException(NOT_FOUND, "non-existant video");
          }


           //TypedFile typedFile  =  new TypedFile(video.getContentType(),file);

           //return new Response(url,200, "found", headers, new TypedFile(mimeType,new File("src/test/resources/temp.mp4")));

          return new ResponseEntity<byte[]>(byteArray, HttpStatus.OK);
      }
      catch(NoSuchElementException e){
       throw new ResponseStatusException(NOT_FOUND, "non-existant video");

      }


  }

        private String getDataUrl(long videoId){
          String url = getUrlBaseForLocalServer() + "/video/" + videoId + "/data";
          return url;
          }

       private String getUrlBaseForLocalServer() {
         HttpServletRequest request =
             ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
         String base =
            "http://"+request.getServerName()
            + ((request.getServerPort() != 80) ? ":"+request.getServerPort() : "");
         return base;
      }




}
