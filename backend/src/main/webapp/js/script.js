// Menu compact pour les petits écrans.
document.addEventListener("DOMContentLoaded", function () {
    const reel = document.querySelector("[data-reel]");
    if (reel) {
        const track = reel.querySelector("[data-reel-track]");
        const slides = Array.from(reel.querySelectorAll(".gym-reel-slide"));
        const dotsContainer = reel.querySelector("[data-reel-dots]");
        const previous = reel.querySelector("[data-reel-prev]");
        const next = reel.querySelector("[data-reel-next]");
        let index = 0;
        let timer;

        slides.forEach(function (_slide, slideIndex) {
            const dot = document.createElement("button");
            dot.type = "button";
            dot.className = "gym-reel-dot";
            dot.setAttribute("aria-label", "Afficher la photo " + (slideIndex + 1));
            dot.addEventListener("click", function () {
                showSlide(slideIndex);
                restartReel();
            });
            dotsContainer.appendChild(dot);
        });

        const dots = Array.from(dotsContainer.querySelectorAll(".gym-reel-dot"));

        function showSlide(nextIndex) {
            index = (nextIndex + slides.length) % slides.length;
            track.style.transform = "translateX(-" + (index * 100) + "%)";
            dots.forEach(function (dot, dotIndex) {
                dot.classList.toggle("is-active", dotIndex === index);
                dot.setAttribute("aria-current", dotIndex === index ? "true" : "false");
            });
        }

        function restartReel() {
            window.clearInterval(timer);
            timer = window.setInterval(function () {
                showSlide(index + 1);
            }, 3200);
        }

        previous.addEventListener("click", function () {
            showSlide(index - 1);
            restartReel();
        });
        next.addEventListener("click", function () {
            showSlide(index + 1);
            restartReel();
        });
        reel.addEventListener("mouseenter", function () {
            window.clearInterval(timer);
        });
        reel.addEventListener("mouseleave", restartReel);
        reel.addEventListener("focusin", function () {
            window.clearInterval(timer);
        });
        reel.addEventListener("focusout", restartReel);

        showSlide(0);
        restartReel();
    }

    const button = document.querySelector(".nav-toggle");
    const navigation = document.querySelector(".public-links");

    if (button && navigation) {
        button.addEventListener("click", function () {
            const isOpen = navigation.classList.toggle("is-open");
            button.setAttribute("aria-expanded", String(isOpen));
        });
    }

    function scrollToSection(section) {
        const header = document.querySelector(".public-header");
        const offset = header ? header.getBoundingClientRect().height + 10 : 10;
        const top = section.getBoundingClientRect().top + window.scrollY - offset;
        const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        window.scrollTo({ top: Math.max(top, 0), behavior: reduceMotion ? "auto" : "smooth" });
    }

    function sectionFromHash() {
        return window.location.hash
            ? document.getElementById(window.location.hash.slice(1))
            : null;
    }

    document.addEventListener("click", function (event) {
        const link = event.target.closest('a[href^="#"]');
        if (!link) return;

        const hash = link.getAttribute("href");
        const section = document.getElementById(hash.slice(1));
        if (!section) return;

        event.preventDefault();
        if (window.location.hash !== hash) {
            window.history.pushState(null, "", hash);
        }
        scrollToSection(section);

        if (navigation && navigation.classList.contains("is-open")) {
            navigation.classList.remove("is-open");
            button.setAttribute("aria-expanded", "false");
        }
    });

    window.addEventListener("popstate", function () {
        const section = sectionFromHash();
        if (section) scrollToSection(section);
    });

    window.addEventListener("load", function () {
        const section = sectionFromHash();
        if (section) scrollToSection(section);
    });
});
