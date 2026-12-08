package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.exception.*;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ContactService {
    private final ContactMessageRepository messages;
    private final WebsiteSettingsRepository settings;
    private final PublishedSnapshotRepository snapshots;
    private final BusinessSupport support;
    private final EntityManager em;
    private final EmailNotifications mail;
    public ContactService(ContactMessageRepository messages,WebsiteSettingsRepository settings,PublishedSnapshotRepository snapshots,BusinessSupport support,EntityManager em,EmailNotifications mail) { this.mail=mail; this.messages=messages; this.settings=settings; this.snapshots=snapshots; this.support=support; this.em=em; }
    @Transactional public void submit(UUID id,ContactSubmitRequest r) {
        support.intakeLock();
        var snapshot=snapshots.findByProfile_IdAndIsCurrentTrue(id).orElseThrow(ResourceNotFoundException::new);
        var config=settings.findByProfile_Id(id).orElseThrow(ResourceNotFoundException::new);
        Object rows=snapshot.getPayload().get("website-settings");
        boolean publishedEnabled=rows instanceof List<?> list && list.stream().anyMatch(x -> x instanceof Map<?,?> map && Boolean.TRUE.equals(map.get("contactFormEnabled")) && !Boolean.TRUE.equals(map.get("maintenanceMode")));
        if(!publishedEnabled || !config.isContactFormEnabled() || config.isMaintenanceMode()) throw new ResourceNotFoundException();
        Instant now=Instant.now();
        if(count(id,now.minusSeconds(60))>=10 || count(id,now.minusSeconds(86400))>=100 || em.createQuery("select count(e) from ContactMessage e where e.createdAt>=:since",Long.class).setParameter("since",now.minusSeconds(86400)).getSingleResult()>=100) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        if(em.createQuery("select count(e) from ContactMessage e where e.senderEmail=:email and e.createdAt>=:since",Long.class).setParameter("email",support.email(r.senderEmail())).setParameter("since",now.minusSeconds(86400)).getSingleResult()>=3)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        ContactMessage e=new ContactMessage(); e.setProfile(config.getProfile()); e.setSenderName(support.text(r.senderName())); e.setSenderEmail(support.email(r.senderEmail())); e.setSubject(support.text(r.subject())); e.setMessage(r.message().strip()); messages.saveAndFlush(e);
        String name=e.getSenderName(),address=e.getSenderEmail(),ref=e.getId().toString();
        if(config.isContactNotifications())mail.afterCommit(EmailTemplateType.CONTACT_NOTIFICATION,config.getContactEmail(),null,Map.of("name",name,"email",address,"reference",ref,"subject",Objects.toString(e.getSubject(),"(No subject)"),"message",e.getMessage()),address);
        mail.afterCommit(EmailTemplateType.CONTACT_ACKNOWLEDGEMENT,address,name,Map.of("name",name,"reference",ref),null);
    }
    // A deliberate synchronous admin action: only mark REPLIED after provider acceptance.
    @Transactional public ContactMessageResponse reply(UUID id,ContactReplyRequest r){
        support.lock();var e=find(id);BusinessSupport.version(e,r.version());
        if(e.getStatus()==ContactMessageStatus.SPAM||e.getStatus()==ContactMessageStatus.ARCHIVED)throw new BadRequestException();
        if(e.getStatus()==ContactMessageStatus.REPLIED&&Objects.equals(e.getReplyNotes(),r.message()))throw new ConflictException();
        try{mail.send(EmailTemplateType.CONTACT_REPLY,e.getSenderEmail(),e.getSenderName(),Map.of("name",e.getSenderName(),"message",r.message(),"reference",id.toString()),null);}catch(RuntimeException ex){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Email acceptance not confirmed");}
        e.setReplyNotes(r.message());e.setStatus(ContactMessageStatus.REPLIED);e.setHandledBy(support.actor());Instant now=Instant.now();if(e.getReadAt()==null)e.setReadAt(now);if(e.getRepliedAt()==null)e.setRepliedAt(now);e=messages.saveAndFlush(e);support.audit("REPLY","ContactMessage",id);return ContactMessageResponse.from(e);
    }
    private long count(UUID id,Instant since) { return em.createQuery("select count(e) from ContactMessage e where e.profile.id=:id and e.createdAt>=:since",Long.class).setParameter("id",id).setParameter("since",since).getSingleResult(); }
    @Transactional(readOnly=true) public PageResponse<ContactMessageResponse> list(int page,int size) { return PageResponse.from(messages.findAll(BusinessSupport.page(page,size,"id")).map(ContactMessageResponse::from)); }
    @Transactional(readOnly=true) public ContactMessageResponse get(UUID id) { return ContactMessageResponse.from(find(id)); }
    private ContactMessage find(UUID id) { return messages.findById(id).orElseThrow(ResourceNotFoundException::new); }
    @Transactional public ContactMessageResponse update(UUID id,ContactUpdateRequest r) {
        support.lock(); ContactMessage e=find(id); BusinessSupport.version(e,r.version()); e.setStatus(r.status()); e.setStarred(r.starred()); e.setReplyNotes(support.text(r.replyNotes())); e.setHandledBy(support.actor());
        Instant now=Instant.now(); if(r.status()==ContactMessageStatus.READ || r.status()==ContactMessageStatus.REPLIED) { if(e.getReadAt()==null)e.setReadAt(now); }
        if(r.status()==ContactMessageStatus.REPLIED && e.getRepliedAt()==null)e.setRepliedAt(now);
        e=messages.saveAndFlush(e); support.audit("UPDATE","ContactMessage",id); return ContactMessageResponse.from(e);
    }
}
