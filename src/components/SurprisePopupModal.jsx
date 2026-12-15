import React from "react";
import { Sparkles, X } from "lucide-react";

export function SurprisePopupModal({
  popup,
  recipientName,
  onNextSurprise,
  onDismiss
}) {
  if (!popup) return null;

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-labelledby="surprise-popup-title"
      onClick={onDismiss}
      data-testid="surprise-popup-dialog"
    >
      <div
        key={popup.id}
        className="modal-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="modal-banner">
          <img
            src="/images/gift_ribbon_banner.jpg"
            alt="Celebration ribbon banner"
            className="modal-banner-img"
          />
          <button
            type="button"
            onClick={onDismiss}
            className="modal-close-btn"
            aria-label="Close surprise popup"
            data-testid="close-surprise-popup-button"
          >
            <X size={20} />
          </button>
        </div>

        <div className="modal-body">
          <div className="modal-badge">
            <Sparkles size={15} />
            <span>{popup.badge}</span>
          </div>

          <h2 id="surprise-popup-title" className="modal-title">
            {popup.message}
          </h2>
          <p className="modal-recipient">For {recipientName}</p>
          <p className="modal-subtitle">{popup.subtitle}</p>

          <div className="modal-actions">
            <button type="button" onClick={onDismiss} className="btn-outline">
              Close
            </button>
            <button
              type="button"
              onClick={onNextSurprise}
              className="btn-royal"
              data-testid="next-surprise-popup-button"
            >
              Next Wish ✨
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
